package com.example.smartlearnfinal.View;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartlearnfinal.Controller.OpenAIAPI;
import com.example.smartlearnfinal.Model.OpenAIRequest;
import com.example.smartlearnfinal.Model.OpenAIResponse;
import com.example.smartlearnfinal.Model.Quiz;
import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.Utils.ApiClient;
import com.example.smartlearnfinal.Utils.BottomNavigationManager;
import com.example.smartlearnfinal.Utils.QuizAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizActivity extends AppCompatActivity {

    private RecyclerView quizRecyclerView;
    private QuizAdapter quizAdapter;
    private List<Quiz> quizList = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);

        // Initialize UI components
        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        // Bottom Navigation setup
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        BottomNavigationManager.setupBottomNavigation(this, bottomNavigationView);

        // Search & Generate Quiz functionality
        EditText searchEditText = findViewById(R.id.searchEditText);
        Button buttonGenerateQuiz = findViewById(R.id.buttonGenerateQuiz);
        buttonGenerateQuiz.setOnClickListener(v -> {
            String quizTitle = searchEditText.getText().toString();
            if (!quizTitle.isEmpty()) {
                sendMessage(quizTitle);
            } else {
                Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            }
        });

        // RecyclerView setup
        quizRecyclerView = findViewById(R.id.quizRecyclerView);
        quizRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        quizAdapter = new QuizAdapter(quizList, this);
        quizRecyclerView.setAdapter(quizAdapter);

        // Firestore setup
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Fetch saved quizzes
        if (currentUser != null) {
            fetchUserQuizzes();
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }

    }

    private void sendMessage(String message) {
        OpenAIAPI apiService = ApiClient.getRetrofitInstance().create(OpenAIAPI.class);

        String prompt = "Generate a quiz with 10 questions based on the following topic: \"" + message + "\".\n" +
                "The quiz should include:\n" +
                "- A real, publicly accessible image URL (MUST be valid and accessible in a browser). Do NOT use placeholders.\n" +
                "- A suitable quiz title\n" +
                "- A short quiz summary (max 40 words) describing the quiz content.\n\n" +
                "Each question should include:\n" +
                "- A question starting with \"Q:\"\n" +
                "- The corresponding answer starting with \"A:\"\n" +
                "- The options for the question\n\n" +
                "Format the response strictly as follows:\n" +
                "Quiz Image: (Provide a direct, working image URL that represents the topic: " + message + ".)\n" +
                "Quiz Title: [Title]\n" +
                "Quiz Info: [Short Description]\n" +
                "Q1: [Question]\n" +
                "A1: [Answer]\n" +
                "Options for Q1: [Option1], [Option2], [Option3], [Option4]\n" +
                "Q2: [Question]\n" +
                "A2: [Answer]\n" +
                "Options for Q2: [Option1], [Option2], [Option3], [Option4]";

        ProgressDialog loadingDialog = new ProgressDialog(this);
        loadingDialog.setMessage("Generating Quiz...");
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        Call<OpenAIResponse> call = apiService.getChatResponse(new OpenAIRequest("gpt-3.5-turbo",
                Collections.singletonList(new OpenAIRequest.Message("user", prompt))));

        call.enqueue(new Callback<OpenAIResponse>() {
            @Override
            public void onResponse(Call<OpenAIResponse> call, Response<OpenAIResponse> response) {
                loadingDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    String reply = response.body().getChoices().get(0).getMessage().getContent();
                    Intent intent = new Intent(QuizActivity.this, QuizIntroActivity.class);
                    intent.putExtra("quizData", reply);
                    startActivity(intent);
                } else {
                    Toast.makeText(QuizActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OpenAIResponse> call, Throwable t) {
                Log.e("API_ERROR", "Request failed: " + t.getMessage());
                loadingDialog.dismiss();
                Toast.makeText(QuizActivity.this, "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUserQuizzes() {
        String userId = currentUser.getUid();

        db.collection("users").document(userId)
                .collection("savedQuizzes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    quizList.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        String quizId = document.getString("quizId");  // ✅ Fetch Firestore document ID as quizId
                        String title = document.getString("title");
                        String imageUrl = document.getString("ImageUrl");
                        String description = document.getString("quizInfo");

                        // Retrieve full quiz data
                        List<String> questions = (List<String>) document.get("questions");
                        List<String> optionsRaw = (List<String>) document.get("options");
                        List<String> correctAnswers = (List<String>) document.get("correctAnswers");

                        // Convert the flattened options back to List<List<String>>
                        List<List<String>> options = new ArrayList<>();
                        if (optionsRaw != null) {
                            for (String optionSet : optionsRaw) {
                                options.add(Arrays.asList(optionSet.split("\\|"))); // ✅ FIXED: Ensuring List<List<String>>
                            }
                        }

                        Quiz quiz = new Quiz(
                                quizId,  // ✅ FIXED: Adding quizId as the first argument
                                title,
                                imageUrl,
                                description,
                                questions != null ? questions : new ArrayList<>(),
                                options != null ? options : new ArrayList<>(), // ✅ Ensuring it's List<List<String>>
                                correctAnswers != null ? correctAnswers : new ArrayList<>()
                        );


                        quizList.add(quiz);
                    }
                    quizAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e("QuizActivity", "Error fetching quizzes", e));
    }



}
