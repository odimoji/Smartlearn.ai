package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartlearnfinal.Controller.OpenAIAPI;
import com.example.smartlearnfinal.Model.OpenAIRequest;
import com.example.smartlearnfinal.Model.OpenAIResponse;
import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.Utils.ApiClient;
import com.example.smartlearnfinal.Utils.FlashcardSetAdapter;
import com.example.smartlearnfinal.Model.FlashcardSetData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GenerateFlashcardsActivity extends AppCompatActivity {
    private EditText searchEditText;
    private Button buttonCreateFlashcards;
    private RecyclerView flashcardRecyclerView;
    private FlashcardSetAdapter adapter;
    private List<FlashcardSetData> flashcardSets;
    private FirebaseFirestore db;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_flashcards);

        searchEditText = findViewById(R.id.searchEditText);
        buttonCreateFlashcards = findViewById(R.id.buttonCreateFlashcards);
        flashcardRecyclerView = findViewById(R.id.flashcardRecyclerView);

        // Initialize Firestore & User
        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        // Set up RecyclerView
        flashcardSets = new ArrayList<>();
        adapter = new FlashcardSetAdapter(flashcardSets, this);
        flashcardRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        flashcardRecyclerView.setAdapter(adapter);

        // Fetch saved flashcard sets
        fetchFlashcardSets();

        // Generate Flashcards Button
        buttonCreateFlashcards.setOnClickListener(v -> {
            String userInput = searchEditText.getText().toString();
            if (!userInput.isEmpty()) {
                sendMessage(userInput);
            } else {
                Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔹 Fetch & Display Saved Flashcard Sets
    private void fetchFlashcardSets() {
        if (user == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = user.getUid();

        db.collection("users").document(userId)
                .collection("flashcardSets")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    flashcardSets.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        String flashcardSetId = document.getId();
                        String title = document.getString("title");
                        String description = document.getString("description");

                        if (title != null && description != null) {
                            flashcardSets.add(new FlashcardSetData(flashcardSetId, title, description));
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e("GenerateFlashcards", "Error fetching flashcard sets", e));
    }

    // 🔹 Send Message to OpenAI for Flashcard Generation
    private void sendMessage(String message) {
        OpenAIAPI apiService = ApiClient.getRetrofitInstance().create(OpenAIAPI.class);
        String prompt = "Generate 9 flashcards based on the following topic: \"" + message + "\".\n" +
                "Each flashcard set should include:\n" +
                "- A title summarizing the topic\n" +
                "- A short description (max 30 words) explaining the flashcard set\n" +
                "- 9 flashcards, each with:\n" +
                "  - A question starting with \"Q:\"\n" +
                "  - The corresponding answer starting with \"A:\"\n\n" +
                "Format it strictly as follows:\n\n" +
                "Title: [Flashcard Set Title]\n" +
                "Description: [Short description of the flashcard set]\n" +
                "Q1: [Question]\n" +
                "A1: [Answer]\n" +
                "Q2: [Question]\n" +
                "A2: [Answer]\n" +
                "... (Continue for all 9 flashcards)";

        OpenAIRequest.Message userMessage = new OpenAIRequest.Message("user", prompt);
        OpenAIRequest request = new OpenAIRequest("gpt-3.5-turbo", Collections.singletonList(userMessage));

        Call<OpenAIResponse> call = apiService.getChatResponse(request);
        call.enqueue(new Callback<OpenAIResponse>() {
            @Override
            public void onResponse(Call<OpenAIResponse> call, Response<OpenAIResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String reply = response.body().getChoices().get(0).getMessage().getContent();
                    saveFlashcardsToFirestore(reply);
                } else {
                    Toast.makeText(GenerateFlashcardsActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OpenAIResponse> call, Throwable t) {
                Toast.makeText(GenerateFlashcardsActivity.this, "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔹 Save Flashcards & Flashcard Set to Firestore
    private void saveFlashcardsToFirestore(String flashcardData) {
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = user.getUid();
        String[] lines = flashcardData.split("\n");

        String title = "";
        String description = "";
        List<Map<String, Object>> flashcardsList = new ArrayList<>();

        // Extract title and description
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith("Title:")) {
                title = lines[i].substring(lines[i].indexOf(":") + 1).trim();
            } else if (lines[i].startsWith("Description:")) {
                description = lines[i].substring(lines[i].indexOf(":") + 1).trim();
            } else if (lines[i].startsWith("Q") && (i + 1) < lines.length && lines[i + 1].startsWith("A")) {
                String question = lines[i].substring(lines[i].indexOf(":") + 1).trim();
                String answer = lines[i + 1].substring(lines[i + 1].indexOf(":") + 1).trim();

                if (question.isEmpty() || answer.isEmpty()) continue;

                Map<String, Object> flashcard = new HashMap<>();
                flashcard.put("question", question);
                flashcard.put("answer", answer);
                flashcard.put("timestamp", System.currentTimeMillis());

                flashcardsList.add(flashcard);
            }
        }

        if (title.isEmpty() || description.isEmpty() || flashcardsList.isEmpty()) {
            Toast.makeText(this, "Error: Missing flashcard data", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Declare as FINAL before using inside lambda
        final String flashcardSetId = db.collection("users").document(userId)
                .collection("flashcardSets").document().getId();

        final String finalTitle = title; // ✅ Make title effectively final

        Map<String, Object> flashcardSet = new HashMap<>();
        flashcardSet.put("title", title);
        flashcardSet.put("description", description);
        flashcardSet.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId)
                .collection("flashcardSets").document(flashcardSetId)
                .set(flashcardSet)
                .addOnSuccessListener(aVoid -> {
                    for (Map<String, Object> flashcard : flashcardsList) {
                        db.collection("users").document(userId)
                                .collection("flashcardSets").document(flashcardSetId)
                                .collection("flashcards").add(flashcard);
                    }

                    // ✅ **Fix: Variable used in lambda should be final**
                    Intent intent = new Intent(GenerateFlashcardsActivity.this, PresentFlashcardsActivity.class);
                    intent.putExtra("flashcardSetId", flashcardSetId);
                    intent.putExtra("flashcardSetTitle", finalTitle); // ✅ Using finalTitle instead
                    startActivity(intent);
                    finish(); // Optional: Close the current activity
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error saving flashcard set", e));
    }


}
