package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.View.StudyPlanDatesActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class StudyPlanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_study_plan);

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        // New Button for Generating Study Plan
        Button generateStudyPlanBtn = findViewById(R.id.generateStudyPlanBtn);
        generateStudyPlanBtn.setOnClickListener(v -> {
            Intent intent = new Intent(StudyPlanActivity.this, StudyPlanDatesActivity.class);
            startActivity(intent);
        });

        // Bottom Navigation Setup
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_study_plan) {
                    return true;
                } else if (itemId == R.id.nav_flashcards) {
                    startActivity(new Intent(StudyPlanActivity.this, GenerateFlashcardsActivity.class));
                    return true;
                } else if (itemId == R.id.nav_quiz) {
                    startActivity(new Intent(StudyPlanActivity.this, QuizActivity.class));
                    return true;
                } else if (itemId == R.id.nav_home) {
                    startActivity(new Intent(StudyPlanActivity.this, HomeActivity.class));
                    return true;
                }
                return false;
            }
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_study_plan);
    }
}
