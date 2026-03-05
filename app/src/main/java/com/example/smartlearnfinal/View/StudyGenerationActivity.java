package com.example.smartlearnfinal.View;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartlearnfinal.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudyGenerationActivity extends AppCompatActivity {
    private String startDate, endDate, studyTime, studyDuration, studyStyle, breakDuration, studyPurpose;
    private List<String> studyTopics;
    private LinearLayout studyPlanLayout;
    private List<Map<String, String>> fullStudyPlan; // Stores the entire study plan

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_generation);

        // Retrieve data from intent
        startDate = getIntent().getStringExtra("startDate");
        endDate = getIntent().getStringExtra("endDate");
        studyTime = getIntent().getStringExtra("studyTime");
        studyDuration = getIntent().getStringExtra("studyDuration");
        studyStyle = getIntent().getStringExtra("studyStyle");
        breakDuration = getIntent().getStringExtra("breakDuration");
        studyTopics = getIntent().getStringArrayListExtra("studyTopics");
        studyPurpose = getIntent().getStringExtra("studyPurpose");

        studyPlanLayout = findViewById(R.id.studyPlanLayout);
        fullStudyPlan = new ArrayList<>();

        generateStudyPlan();
    }

    private void generateStudyPlan() {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        Calendar startCal = Calendar.getInstance();
        Calendar endCal = Calendar.getInstance();

        try {
            startCal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(startDate));
            endCal.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(endDate));
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        long totalDays = ((endCal.getTimeInMillis() - startCal.getTimeInMillis()) / (1000 * 60 * 60 * 24)) + 1; // Include last day

        // Define study slots dynamically
        int sessionLength = studyDuration.equals("Long Study") ? 120 : (studyDuration.equals("Short Study") ? 60 : 30);
        int breakTime = breakDuration.equals("Long Breaks") ? 60 : 15;

        for (int day = 0; day < totalDays; day++) {
            Calendar sessionCal = (Calendar) startCal.clone();
            sessionCal.add(Calendar.DAY_OF_YEAR, day);
            String formattedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(sessionCal.getTime());
            addDateBox(formattedDate);

            List<String> timeSlots = new ArrayList<>();
            if (studyTime.equals("Morning")) {
                timeSlots.add("07:00 AM");
                timeSlots.add("09:00 AM");
                timeSlots.add("10:00 AM");
                timeSlots.add("12:00 PM");
            } else {
                timeSlots.add("04:00 PM");
                timeSlots.add("06:00 PM");
                timeSlots.add("07:00 PM");
                timeSlots.add("09:00 PM");
            }

            int topicIndex = day % studyTopics.size();
            Calendar currentTime = (Calendar) sessionCal.clone();

            for (int i = 0; i < timeSlots.size(); i += 2) {
                String startTime = sdf.format(currentTime.getTime());
                currentTime.add(Calendar.MINUTE, sessionLength);
                String endTime = sdf.format(currentTime.getTime());
                String topic = studyTopics.get(topicIndex);

                addStudyRow(startTime + " - " + endTime, topic);
                saveStudySlot(formattedDate, startTime, endTime, topic);

                if (i < timeSlots.size() - 2) {
                    String breakStart = sdf.format(currentTime.getTime());
                    currentTime.add(Calendar.MINUTE, breakTime);
                    String breakEnd = sdf.format(currentTime.getTime());
                    addStudyRow(breakStart + " - " + breakEnd, "Break");
                    saveStudySlot(formattedDate, breakStart, breakEnd, "Break");
                }

                if (i == 2) {
                    addStudyRow(startTime + " - " + endTime, "Flashcards on " + topic);
                    saveStudySlot(formattedDate, startTime, endTime, "Flashcards on " + topic);
                    addStudyRow(endTime + " - " + sdf.format(currentTime.getTime()), "Quiz on " + topic);
                    saveStudySlot(formattedDate, endTime, sdf.format(currentTime.getTime()), "Quiz on " + topic);
                }
            }
        }

        // Save the entire study plan to Firestore
        saveStudyPlan(startDate, endDate, fullStudyPlan);
    }

    private void addDateBox(String date) {
        View dateView = LayoutInflater.from(this).inflate(R.layout.item_date_box, studyPlanLayout, false);
        TextView dateTextView = dateView.findViewById(R.id.dateText);
        dateTextView.setText(date);
        studyPlanLayout.addView(dateView);
    }

    private void addStudyRow(String time, String activity) {
        View rowView = LayoutInflater.from(this).inflate(R.layout.item_study_row, studyPlanLayout, false);
        TextView timeTextView = rowView.findViewById(R.id.timeSlotText);
        TextView activityTextView = rowView.findViewById(R.id.activityText);

        timeTextView.setText(time);
        activityTextView.setText(activity);

        studyPlanLayout.addView(rowView);
    }

    private void saveStudySlot(String date, String startTime, String endTime, String activity) {
        Map<String, String> studySlot = new HashMap<>();
        studySlot.put("date", date);
        studySlot.put("startTime", startTime);
        studySlot.put("endTime", endTime);
        studySlot.put("activity", activity);
        fullStudyPlan.add(studySlot);
    }

    private void saveStudyPlan(String startDate, String endDate, List<Map<String, String>> studyPlan) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = user.getUid();

        Map<String, Object> studyPlanData = new HashMap<>();
        studyPlanData.put("startDate", startDate);
        studyPlanData.put("endDate", endDate);
        studyPlanData.put("studyPlan", studyPlan);
        studyPlanData.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId)
                .collection("studyPlans").add(studyPlanData)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(this, "Full Study Plan Saved!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error saving study plan", Toast.LENGTH_SHORT).show());
    }
}
