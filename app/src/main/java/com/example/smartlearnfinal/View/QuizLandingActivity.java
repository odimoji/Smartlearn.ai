package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartlearnfinal.Model.Quiz;
import com.example.smartlearnfinal.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizLandingActivity extends AppCompatActivity {

    private TextView questionText, questionCounter;
    private RadioGroup optionsGroup;
    private RadioButton option1, option2, option3, option4;
    private Button continueButton;

    private List<String> questions;
    private List<List<String>> options;
    private List<String> answers;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private List<String> failedQuestions = new ArrayList<>();
    private List<String> correctAnswers = new ArrayList<>();

    private String quizId; // Store quiz ID to determine if it's a retake or a new quiz
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_landing);

        // Initialize views
        questionText = findViewById(R.id.questionText);
        questionCounter = findViewById(R.id.questionCounter);
        optionsGroup = findViewById(R.id.optionsGroup);
        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);
        continueButton = findViewById(R.id.submitBtn);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Retrieve Data from Intent
        quizId = getIntent().getStringExtra("quizId");

        if (quizId != null) {
            // Load the existing quiz if quizId is provided
            loadQuizFromFirestore(quizId);
        } else {
            // This is a new quiz, retrieve it from Intent data
            Quiz quiz = (Quiz) getIntent().getSerializableExtra("quiz");

            if (quiz != null && quiz.getQuestions() != null && !quiz.getQuestions().isEmpty() &&
                    quiz.getOptions() != null && !quiz.getOptions().isEmpty() &&
                    quiz.getAnswers() != null && !quiz.getAnswers().isEmpty()) {

                questions = quiz.getQuestions();
                options = quiz.getOptions();
                answers = quiz.getAnswers();

                // Ensure quiz title is not null
                String quizTitle = quiz.getQuizTitle() != null ? quiz.getQuizTitle() : "Untitled Quiz";
                String quizImage = quiz.getQuizImageUrl() != null ? quiz.getQuizImageUrl() : "No image";
                String quizInfo = quiz.getQuizInfo() != null ? quiz.getQuizInfo() : "No info";

                // Generate a new ID for the new quiz
                quizId = db.collection("users").document(currentUser.getUid())
                        .collection("savedQuizzes").document().getId();

                // Save the quiz to Firestore
                saveQuizToFirestore(quizId, quizTitle, quizImage, quizInfo, questions, options, answers);

                // Display the first question
                displayQuestion();
            } else {
                Toast.makeText(this, "Error: Incomplete quiz data received", Toast.LENGTH_SHORT).show();
                finish(); // Close the activity if no data is available
            }
        }

        // Continue button logic
        continueButton.setOnClickListener(v -> {
            checkAnswer();
            if (currentQuestionIndex < questions.size() - 1) {
                currentQuestionIndex++;
                displayQuestion();
            } else {
                // Pass quizId to summary for retake tracking
                Intent intent = new Intent(QuizLandingActivity.this, QuizSummaryActivity.class);
                intent.putExtra("quizId", quizId);
                intent.putExtra("score", score);
                intent.putStringArrayListExtra("failedQuestions", (ArrayList<String>) failedQuestions);
                intent.putStringArrayListExtra("correctAnswers", (ArrayList<String>) correctAnswers);

                // Debugging logs
                Log.d("QuizLandingActivity", "Passing data to QuizSummary:");
                Log.d("QuizLandingActivity", "Score: " + score);
                Log.d("QuizLandingActivity", "Failed Questions: " + failedQuestions.toString());
                Log.d("QuizLandingActivity", "Correct Answers: " + correctAnswers.toString());

                startActivity(intent);
                finish();
            }
        });
    }

    private void loadQuizFromFirestore(String quizId) {
        String userId = currentUser.getUid();

        // 🔍 Query Firestore for the document where quizId matches
        db.collection("users").document(userId)
                .collection("savedQuizzes")
                .whereEqualTo("quizId", quizId)  // ✅ Find the quiz by its field, not document ID
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0); // ✅ Get the first matching document

                        // Retrieve quiz details
                        questions = (List<String>) document.get("questions");
                        List<String> storedOptions = (List<String>) document.get("options");
                        answers = (List<String>) document.get("correctAnswers");

                        // Convert stored options back to List<List<String>>
                        options = new ArrayList<>();
                        for (String opt : storedOptions) {
                            options.add(List.of(opt.split("\\|"))); // Split options using "|"
                        }

                        // Log success
                        Log.d("QuizLandingActivity", "Successfully retrieved quiz: " + quizId);
                        displayQuestion();
                    } else {
                        Toast.makeText(this, "Error: Quiz not found", Toast.LENGTH_SHORT).show();
                        Log.e("QuizLandingActivity", "No quiz found for quizId: " + quizId);
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading quiz: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("QuizLandingActivity", "Error loading quiz", e);
                });
    }


    private void displayQuestion() {
        questionText.setText(questions.get(currentQuestionIndex));
        questionCounter.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
        optionsGroup.clearCheck();

        List<String> currentOptions = options.get(currentQuestionIndex);
        option1.setText(currentOptions.get(0));
        option2.setText(currentOptions.get(1));
        option3.setText(currentOptions.get(2));
        option4.setText(currentOptions.get(3));
    }

    private void checkAnswer() {
        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedAnswer = selectedRadioButton.getText().toString();
        String correctAnswer = answers.get(currentQuestionIndex);

        if (selectedAnswer.equals(correctAnswer)) {
            score++;
        } else {
            failedQuestions.add(questions.get(currentQuestionIndex));
            correctAnswers.add(correctAnswer);
        }
    }

    private void saveQuizToFirestore(String quizId, String title, String quizImageUrl, String quizInfo,
                                     List<String> questions, List<List<String>> options, List<String> correctAnswers) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = user.getUid();

        // 🔹 Generate quizId only if it's a new quiz
        if (quizId == null) {
            quizId = db.collection("users").document(userId)
                    .collection("savedQuizzes").document().getId();
        }

        // Convert List<List<String>> to List<String> for Firestore storage
        List<String> flattenedOptions = new ArrayList<>();
        for (List<String> optionSet : options) {
            flattenedOptions.add(String.join("|", optionSet));
        }

        Map<String, Object> quizData = new HashMap<>();
        quizData.put("quizId", quizId);  // ✅ Store quizId in Firestore
        quizData.put("title", title);
        quizData.put("ImageUrl", quizImageUrl);
        quizData.put("quizInfo", quizInfo);
        quizData.put("questions", questions);
        quizData.put("options", flattenedOptions);
        quizData.put("correctAnswers", correctAnswers);
        quizData.put("timestamp", System.currentTimeMillis());

        // Generate a unique ID for the quiz
        final String newQuizId = db.collection("users").document(userId)
                .collection("savedQuizzes").document().getId(); // ✅ FIXED: Using a final variable

        db.collection("users").document(userId)
                .collection("savedQuizzes").document(newQuizId) // ✅ FIXED: Using newQuizId instead of quizId
                .set(quizData)
                .addOnSuccessListener(aVoid ->
                        Log.d("QuizLandingActivity", "Quiz saved with ID: " + newQuizId)); // ✅ FIXED: Using newQuizId inside lambda

// ✅ Assign newQuizId to quizId to maintain reference
        quizId = newQuizId;

    }

}
