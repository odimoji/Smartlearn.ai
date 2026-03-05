package com.example.smartlearnfinal.View;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartlearnfinal.Model.Flashcard;
import com.example.smartlearnfinal.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class PresentFlashcardsActivity extends AppCompatActivity {

    private Button[] flashcardButtons = new Button[9];
    private List<Flashcard> flashcards = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private String flashcardSetId;
    private String flashcardData; // Stores new flashcard data from Intent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_present_flashcards);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Get Flashcard Set ID and Flashcard Data from Intent
        flashcardSetId = getIntent().getStringExtra("flashcardSetId");
        flashcardData = getIntent().getStringExtra("flashcardData");

        // Initialize UI Elements
        flashcardButtons[0] = findViewById(R.id.buttonCreateFlashcards1);
        flashcardButtons[1] = findViewById(R.id.buttonCreateFlashcards2);
        flashcardButtons[2] = findViewById(R.id.buttonCreateFlashcards3);
        flashcardButtons[3] = findViewById(R.id.buttonCreateFlashcards4);
        flashcardButtons[4] = findViewById(R.id.buttonCreateFlashcards5);
        flashcardButtons[5] = findViewById(R.id.buttonCreateFlashcards6);
        flashcardButtons[6] = findViewById(R.id.buttonCreateFlashcards7);
        flashcardButtons[7] = findViewById(R.id.buttonCreateFlashcards8);
        flashcardButtons[8] = findViewById(R.id.buttonCreateFlashcards9);

        // Decide whether to fetch from Firestore or parse Intent data
        if (flashcardData != null) {
            // 🔹 If flashcardData exists, parse it (New flashcards from AI)
            parseFlashcardData(flashcardData);
            displayFlashcards();
        } else if (flashcardSetId != null) {
            // 🔹 If flashcardSetId exists, fetch from Firestore (Old flashcards)
            fetchFlashcardsFromFirestore();
        } else {
            Toast.makeText(this, "No Flashcard Data Found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /** 🔹 Fetch flashcards from Firestore */
    private void fetchFlashcardsFromFirestore() {
        if (currentUser == null) return;

        String userId = currentUser.getUid();

        db.collection("users").document(userId)
                .collection("flashcardSets").document(flashcardSetId)
                .collection("flashcards")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    flashcards.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        String question = document.getString("question");
                        String answer = document.getString("answer");

                        if (question != null && answer != null) {
                            flashcards.add(new Flashcard(question, answer));
                        }
                    }
                    displayFlashcards();
                })
                .addOnFailureListener(e -> Log.e("PresentFlashcards", "Error fetching flashcards", e));
    }

    /** 🔹 Parse AI-generated flashcard data from Intent */
    private void parseFlashcardData(String data) {
        String[] lines = data.split("\n");
        for (int i = 0; i < lines.length - 1; i++) {
            if (lines[i].startsWith("Q") && lines[i + 1].startsWith("A")) {
                String question = lines[i].substring(lines[i].indexOf(":") + 1).trim();
                String answer = lines[i + 1].substring(lines[i + 1].indexOf(":") + 1).trim();
                flashcards.add(new Flashcard(question, answer));
            }
        }
    }

    /** 🔹 Display flashcards in UI */
    private void displayFlashcards() {
        for (int i = 0; i < flashcards.size() && i < flashcardButtons.length; i++) {
            int index = i;
            flashcardButtons[i].setText(flashcards.get(i).getQuestion());

            flashcardButtons[i].setOnClickListener(v -> flipCard(flashcardButtons[index], flashcards.get(index)));
        }
    }

    /** 🔹 Flip animation for flashcards */
    private void flipCard(Button button, Flashcard flashcard) {
        AnimatorSet flipOut = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.flip_out);
        AnimatorSet flipIn = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.flip_in);

        flipOut.setTarget(button);
        flipIn.setTarget(button);

        flipOut.start();
        flipOut.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                flashcard.flip();
                button.setText(flashcard.isFlipped() ? flashcard.getAnswer() : flashcard.getQuestion());
                flipIn.start();
            }
        });
    }
}
