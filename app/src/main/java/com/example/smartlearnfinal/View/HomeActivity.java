package com.example.smartlearnfinal.View;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartlearnfinal.View.QuizActivity;
import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.View.StudyPlanActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Find buttons by their IDs
        Button buttonCreateFlashcards = findViewById(R.id.buttonCreateFlashcards);
        Button buttonGenerateQuiz = findViewById(R.id.buttonGenerateQuiz);
        Button buttonCreateStudyPlan = findViewById(R.id.buttonCreateStudyPlan);

        // Set click listeners for each button
        buttonCreateFlashcards.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, GenerateFlashcardsActivity.class);
                startActivity(intent);
            }
        });

        buttonGenerateQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, QuizActivity.class);
                startActivity(intent);
            }
        });

        buttonCreateStudyPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, StudyPlanActivity.class);
                startActivity(intent);
            }
        });

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    return true;
                } else if (itemId == R.id.nav_flashcards) {
                    startActivity(new Intent(HomeActivity.this, GenerateFlashcardsActivity.class));
                    return true;
                } else if (itemId == R.id.nav_quiz) {
                    startActivity(new Intent(HomeActivity.this, QuizActivity.class));
                    return true;
                } else if (itemId == R.id.nav_study_plan) {
                    startActivity(new Intent(HomeActivity.this, StudyPlanActivity.class));
                    return true;
                }
                return false;
            }
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }
}
