package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.smartlearnfinal.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizSummaryActivity extends AppCompatActivity {

    private TextView scoreText;
    private LinearLayout failedQuestionsLayout;
    private Button retakeQuizButton;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private String quizId; // Store the quiz ID for fetching old quiz results

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_summary);

        scoreText = findViewById(R.id.scoreText);
        failedQuestionsLayout = findViewById(R.id.failedQuestionsLayout);
        retakeQuizButton = findViewById(R.id.retakeQuizButton);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Retrieve data from intent
        quizId = getIntent().getStringExtra("quizId");
        int score = getIntent().getIntExtra("score", -1);
        List<String> failedQuestions = getIntent().getStringArrayListExtra("failedQuestions");
        List<String> correctAnswers = getIntent().getStringArrayListExtra("correctAnswers");

        // Log received data for debugging
        Log.d("QuizSummaryActivity", "Received quizId: " + quizId);
        Log.d("QuizSummaryActivity", "Score: " + score);
        Log.d("QuizSummaryActivity", "Failed Questions: " + failedQuestions);
        Log.d("QuizSummaryActivity", "Correct Answers: " + correctAnswers);

        if (score != -1) {
            // Show data from intent and save results
            processQuizResults(quizId, score, failedQuestions, correctAnswers);
        } else if (quizId != null) {
            // Fetch from Firestore if ID exists but no intent data
            fetchOldQuizResults();
        } else {
            Toast.makeText(this, "Error: No quiz data found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Retake quiz logic
        retakeQuizButton.setOnClickListener(v -> retakeQuiz());
    }

    private void fetchOldQuizResults() {
        if (currentUser == null || quizId == null) {
            Toast.makeText(this, "No quiz data found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = currentUser.getUid();

        db.collection("users").document(userId)
                .collection("quizResults").document(quizId) // 🔹 Correctly fetching using quizId
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        int savedScore = documentSnapshot.getLong("score").intValue();
                        List<String> failedQ = (List<String>) documentSnapshot.get("failedQuestions");
                        List<String> correctA = (List<String>) documentSnapshot.get("correctAnswers");

                        processQuizResults(quizId, savedScore, failedQ, correctA);
                    } else {
                        Toast.makeText(this, "No previous results found!", Toast.LENGTH_SHORT).show();
                        Log.e("QuizSummary", "No quiz results found for quizId: " + quizId);
                    }
                })
                .addOnFailureListener(e -> Log.e("QuizSummary", "Error fetching old quiz", e));
    }

    private void processQuizResults(String quizId, int score, List<String> failedQuestions, List<String> correctAnswers) {
        if (failedQuestions == null) failedQuestions = new ArrayList<>();
        if (correctAnswers == null) correctAnswers = new ArrayList<>();

        scoreText.setText("Final Score: " + score);

        // Save quiz results if this is a new quiz attempt
        saveQuizResults(quizId, score, failedQuestions, correctAnswers);

        // Display failed questions & correct answers
        failedQuestionsLayout.removeAllViews();
        if (!failedQuestions.isEmpty()) {
            for (int i = 0; i < failedQuestions.size(); i++) {
                TextView questionView = new TextView(this);
                questionView.setText("❌ " + failedQuestions.get(i));
                questionView.setTextSize(16);
                failedQuestionsLayout.addView(questionView);

                TextView correctAnswerView = new TextView(this);
                correctAnswerView.setText("✔ Correct Answer: " + correctAnswers.get(i));
                correctAnswerView.setTextSize(14);
                correctAnswerView.setTextColor(ContextCompat.getColor(this, R.color.green));
                failedQuestionsLayout.addView(correctAnswerView);
            }
        } else {
            TextView noMistakes = new TextView(this);
            noMistakes.setText("✅ No mistakes! Well done!");
            noMistakes.setTextSize(16);
            failedQuestionsLayout.addView(noMistakes);
        }
    }

    private void saveQuizResults(String quizId, int score, List<String> failedQuestions, List<String> correctAnswers) {
        if (currentUser == null || quizId == null) return;

        String userId = currentUser.getUid();

        Map<String, Object> quizResult = new HashMap<>();
        quizResult.put("quizId", quizId);  // ✅ Store quizId properly
        quizResult.put("score", score);
        quizResult.put("failedQuestions", failedQuestions);
        quizResult.put("correctAnswers", correctAnswers);
        quizResult.put("timestamp", System.currentTimeMillis());

        // 🔍 First, check if a result already exists for this quiz
        db.collection("users").document(userId)
                .collection("quizResults")
                .whereEqualTo("quizId", quizId) // ✅ Find existing result
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // 🔄 Overwrite existing result
                        DocumentSnapshot existingResult = queryDocumentSnapshots.getDocuments().get(0);
                        String existingResultId = existingResult.getId();

                        db.collection("users").document(userId)
                                .collection("quizResults").document(existingResultId)
                                .set(quizResult) // ✅ Overwrites instead of adding new
                                .addOnSuccessListener(aVoid -> Log.d("QuizSummary", "Quiz result updated!"))
                                .addOnFailureListener(e -> Log.e("QuizSummary", "Error updating quiz result", e));

                    } else {
                        // 🆕 Create a new result if none exists
                        db.collection("users").document(userId)
                                .collection("quizResults").document(quizId) // ✅ Store using quizId
                                .set(quizResult)
                                .addOnSuccessListener(documentReference -> Log.d("QuizSummary", "New quiz result saved!"))
                                .addOnFailureListener(e -> Log.e("QuizSummary", "Error saving quiz result", e));
                    }
                })
                .addOnFailureListener(e -> Log.e("QuizSummary", "Error checking for existing quiz result", e));
    }



    private void retakeQuiz() {
        Intent intent = new Intent(QuizSummaryActivity.this, QuizLandingActivity.class);
        intent.putExtra("quizId", quizId); // Pass the quiz ID to load the same quiz
        startActivity(intent);
        finish();
    }

}
