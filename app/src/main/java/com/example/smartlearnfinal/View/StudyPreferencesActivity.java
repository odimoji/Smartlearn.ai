package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartlearnfinal.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class StudyPreferencesActivity extends AppCompatActivity {

    private MaterialButtonToggleGroup timeGroup, durationGroup, styleGroup, breakGroup;
    private String studyTime, studyDuration, studyStyle, breakDuration;
    private String startDate, endDate; // Retrieved from previous screen

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_preferences);

        // Retrieve study dates from intent
        Intent intent = getIntent();
        startDate = intent.getStringExtra("startDate");
        endDate = intent.getStringExtra("endDate");

        // Initialize UI components
        timeGroup = findViewById(R.id.timeGroup);
        durationGroup = findViewById(R.id.durationGroup);
        styleGroup = findViewById(R.id.styleGroup);
        breakGroup = findViewById(R.id.breakGroup);
        Button continueButton = findViewById(R.id.continueButton);
        Button backButton = findViewById(R.id.backButton);

        // Set listeners for preference selection
        setupToggleGroup(timeGroup, new int[]{R.id.morningButton, R.id.eveningButton}, (selectedId) -> {
            studyTime = (selectedId == R.id.morningButton) ? "Morning" : "Evening";
        });

        setupToggleGroup(durationGroup, new int[]{R.id.longStudyButton, R.id.shortStudyButton}, (selectedId) -> {
            studyDuration = (selectedId == R.id.longStudyButton) ? "Long Study" : "Short Study";
        });

        setupToggleGroup(styleGroup, new int[]{R.id.repetitionButton, R.id.varietyButton}, (selectedId) -> {
            studyStyle = (selectedId == R.id.repetitionButton) ? "Repetition" : "Variety";
        });

        setupToggleGroup(breakGroup, new int[]{R.id.longBreakButton, R.id.shortBreakButton}, (selectedId) -> {
            breakDuration = (selectedId == R.id.longBreakButton) ? "Long Breaks" : "Short Breaks";
        });

        // Continue button click listener
        continueButton.setOnClickListener(v -> {
            if (studyTime != null && studyDuration != null && studyStyle != null && breakDuration != null) {
                Intent nextIntent = new Intent(StudyPreferencesActivity.this, StudyTopicsActivity.class);
                nextIntent.putExtra("startDate", startDate);
                nextIntent.putExtra("endDate", endDate);
                nextIntent.putExtra("studyTime", studyTime);
                nextIntent.putExtra("studyDuration", studyDuration);
                nextIntent.putExtra("studyStyle", studyStyle);
                nextIntent.putExtra("breakDuration", breakDuration);
                startActivity(nextIntent);
            } else {
                Toast.makeText(this, "Please select all preferences!", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button to return to the previous activity
        backButton.setOnClickListener(v -> finish());
    }

    // Helper method to setup toggle group selection handling
    private void setupToggleGroup(MaterialButtonToggleGroup group, int[] buttonIds, SelectionCallback callback) {
        group.addOnButtonCheckedListener((toggleGroup, checkedId, isChecked) -> {
            if (isChecked) {
                for (int id : buttonIds) {
                    if (id != checkedId) {
                        ((MaterialButton) findViewById(id)).setChecked(false);
                    }
                }
                callback.onSelected(checkedId);
            }
        });
    }

    // Functional interface for handling selection
    interface SelectionCallback {
        void onSelected(int selectedId);
    }
}
