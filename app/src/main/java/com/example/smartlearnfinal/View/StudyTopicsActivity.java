package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartlearnfinal.R;
import java.util.ArrayList;

public class StudyTopicsActivity extends AppCompatActivity {
    private EditText topicInput;
    private LinearLayout topicListLayout;
    private ArrayList<String> studyTopics = new ArrayList<>();
    private String startDate, endDate, studyTime, studyDuration, studyStyle, breakDuration, studyPurpose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_topics);

        // Retrieve data from Intent
        Intent intent = getIntent();
        startDate = intent.getStringExtra("startDate");
        endDate = intent.getStringExtra("endDate");
        studyTime = intent.getStringExtra("studyTime");
        studyDuration = intent.getStringExtra("studyDuration");
        studyStyle = intent.getStringExtra("studyStyle");
        breakDuration = intent.getStringExtra("breakDuration");

        // Initialize UI elements
        topicInput = findViewById(R.id.topicInput);
        topicListLayout = findViewById(R.id.topicListLayout);
        Button addTopicButton = findViewById(R.id.addTopicButton);
        Button continueButton = findViewById(R.id.continueButton);
        Button backButton = findViewById(R.id.backButton);

        // Add topic button
        addTopicButton.setOnClickListener(v -> {
            String topic = topicInput.getText().toString().trim();
            if (!topic.isEmpty()) {
                studyTopics.add(topic);
                addTopicToView(topic);
                topicInput.setText("");
            } else {
                Toast.makeText(this, "Please enter a topic", Toast.LENGTH_SHORT).show();
            }
        });

        // Continue button
        continueButton.setOnClickListener(v -> {
            if (studyTopics.isEmpty()) {
                Toast.makeText(this, "Please add at least one study topic", Toast.LENGTH_SHORT).show();
                return;
            }

            // Determine study purpose
            CheckBox examsCheckBox = findViewById(R.id.option4);
            CheckBox projectCheckBox = findViewById(R.id.option4);
            CheckBox selfLearningCheckBox = findViewById(R.id.option4);

            if (examsCheckBox.isChecked()) studyPurpose = "Exams";
            else if (projectCheckBox.isChecked()) studyPurpose = "Project Building";
            else if (selfLearningCheckBox.isChecked()) studyPurpose = "Self Directed Learning";
            else {
                Toast.makeText(this, "Please select a study purpose", Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass data to StudyPlanGenerationActivity
            Intent nextIntent = new Intent(StudyTopicsActivity.this, StudyGenerationActivity.class);
            nextIntent.putExtra("startDate", startDate);
            nextIntent.putExtra("endDate", endDate);
            nextIntent.putExtra("studyTime", studyTime);
            nextIntent.putExtra("studyDuration", studyDuration);
            nextIntent.putExtra("studyStyle", studyStyle);
            nextIntent.putExtra("breakDuration", breakDuration);
            nextIntent.putExtra("studyTopics", studyTopics);
            nextIntent.putExtra("studyPurpose", studyPurpose);
            startActivity(nextIntent);
        });

        // Back button
        backButton.setOnClickListener(v -> finish());
    }

    private void addTopicToView(String topic) {
        TextView textView = new TextView(this);
        textView.setText(topic);
        textView.setTextSize(16);
        topicListLayout.addView(textView);
    }
}
