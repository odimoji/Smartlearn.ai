package com.example.smartlearnfinal.Utils;

import android.content.Context;
import android.content.Intent;
import android.view.MenuItem;

import androidx.annotation.NonNull;

import com.example.smartlearnfinal.R;
import com.example.smartlearnfinal.View.GenerateFlashcardsActivity;
import com.example.smartlearnfinal.View.HomeActivity;
import com.example.smartlearnfinal.View.StudyPlanActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavigationManager {
    public static void setupBottomNavigation(Context context, BottomNavigationView bottomNavigationView) {
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_quiz) {
                    // Handle quiz item click
                    return true;
                } else if (itemId == R.id.nav_home) {
                    context.startActivity(new Intent(context, HomeActivity.class));
                    return true;
                } else if (itemId == R.id.nav_flashcards) {
                    context.startActivity(new Intent(context, GenerateFlashcardsActivity.class));
                    return true;
                } else if (itemId == R.id.nav_study_plan) {
                    context.startActivity(new Intent(context, StudyPlanActivity.class));
                    return true;
                }
                return false;
            }
        });
    }
}
