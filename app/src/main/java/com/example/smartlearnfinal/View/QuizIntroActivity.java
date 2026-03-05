package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.smartlearnfinal.Model.Quiz;
import com.example.smartlearnfinal.View.QuizLandingActivity;
import com.example.smartlearnfinal.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizIntroActivity extends AppCompatActivity {

    private ImageView quizImage;
    private TextView quizTitle, quizContent;
    private String quizData; // Store quiz data for passing to next activity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz_intro);

        // Initialize views
        quizImage = findViewById(R.id.quizImage);
        quizTitle = findViewById(R.id.QuizTitle);
        quizContent = findViewById(R.id.quizText);

        // Get quiz data from Intent
        quizData = getIntent().getStringExtra("quizData");

        if (quizData != null && !quizData.isEmpty()) {
            populateQuizIntro(quizData);
        } else {
            Toast.makeText(this, "No quiz data received", Toast.LENGTH_SHORT).show();
            quizTitle.setText("Quiz Title: Not Available");
            quizContent.setText("Description: Not Available");
            // quizImage.setImageResource(R.drawable.placeholder_image); // Default image
        }

        // Start Quiz Button
        Button startButton = findViewById(R.id.buttonStartQuiz);

        startButton.setOnClickListener(v -> {
            // Assuming you extracted the quiz data
            String quizId = extractData(quizData, "Quiz Id:");
            String quizTitle = extractData(quizData, "Quiz Title:");
            String quizInfo = extractData(quizData, "Quiz Info:");
            String quizImageUrl = extractData(quizData, "Quiz Image:");

            List<String> questions = extractQuestions(quizData);
            List<List<String>> options = extractOptions(quizData);
            List<String> answers = extractAnswers(quizData);

            // Create a new Quiz object
            Quiz quiz = new Quiz(quizId, quizTitle, quizInfo, quizImageUrl, questions, options, answers );

            // Pass the Quiz object via Intent
            Intent intent = new Intent(QuizIntroActivity.this, QuizLandingActivity.class);
            intent.putExtra("quiz", quiz);  // Passing the Quiz object
            startActivity(intent);
        });
    }

    /**
     * Populate the quiz intro with title, image, and description
     */
    private void populateQuizIntro(String quizData) {
        String quizImageUrl = extractData(quizData, "Quiz Image:");
        String quizTitleText = extractData(quizData, "Quiz Title:");
        String quizInfoText = extractData(quizData, "Quiz Info:");

        // Load image using Glide with placeholders
        Glide.with(this)
                .load(quizImageUrl)
                //.placeholder(R.drawable.placeholder_image) // While loading
                //.error(R.drawable.error_image) // If loading fails
                .into(quizImage);

        // Set title and description, handle missing data
        quizTitle.setText(!quizTitleText.equals("Not Available") ? quizTitleText : "Quiz Title: Not Available");
        quizContent.setText(!quizInfoText.equals("Not Available") ? quizInfoText : "Description: Not Available");


        Log.d("QuizIntroActivity", "Raw Quiz Data: " + quizData);
        Log.d("QuizIntroActivity", "Extracted Image URL: " + quizImageUrl);
        Log.d("QuizIntroActivity", "Extracted Image URL: " + quizImageUrl);


    }

    /**
     * Helper method to extract data from quizData
     */
    private String extractData(String data, String key) {
        String[] lines = data.split("\n");
        for (String line : lines) {
            if (line.startsWith(key)) {
                return line.replace(key, "").trim();
            }
        }
        return "Not Available"; // Default if key not found
    }

    private List<String> extractQuestions(String quizData) {
        List<String> questions = new ArrayList<>();
        String[] lines = quizData.split("\n");

        for (String line : lines) {
            if (line.matches("Q\\d+:.*")) { // Match "Q1:", "Q2:", etc.
                questions.add(line.replaceFirst("Q\\d+: ", "").trim());
            }
        }
        return questions;
    }


    private List<List<String>> extractOptions(String quizData) {
        List<List<String>> optionsList = new ArrayList<>();
        String[] lines = quizData.split("\n");

        for (String line : lines) {
            if (line.matches("Options for Q\\d+:.*")) {
                String optionsText = line.replaceFirst("Options for Q\\d+: ", "").trim();

                // Ensure the format is correct and remove unwanted text
                optionsText = optionsText.replaceAll("[^a-zA-Z0-9,\\s]", "");  // Remove unexpected characters
                String[] splitOptions = optionsText.split(",\\s*");

                if (splitOptions.length == 4) {
                    optionsList.add(Arrays.asList(splitOptions));
                } else {
                    Log.e("QuizIntroActivity", "Error: Incorrect number of options.");
                }
            }
        }
        return optionsList;
    }



    private List<String> extractAnswers(String quizData) {
        List<String> answers = new ArrayList<>();
        String[] lines = quizData.split("\n");

        for (String line : lines) {
            if (line.matches("A\\d+:.*")) { // Match "A1:", "A2:", etc.
                answers.add(line.replaceFirst("A\\d+: ", "").trim());
            }
        }
        return answers;
    }


}
