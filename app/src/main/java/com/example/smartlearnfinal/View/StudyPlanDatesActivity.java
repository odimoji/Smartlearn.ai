package com.example.smartlearnfinal.View;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.smartlearnfinal.R;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class StudyPlanDatesActivity extends AppCompatActivity {
    private EditText startDateInput, endDateInput;
    private Calendar startCalendar, endCalendar;
    private String startDate, endDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_plan_dates);

        // Initialize UI elements
        startDateInput = findViewById(R.id.startDateInput);
        endDateInput = findViewById(R.id.endDateInput);
        Button continueButton = findViewById(R.id.continueButton);
        Button backButton = findViewById(R.id.backButton);

        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();

        // Click listeners for date selection
        startDateInput.setOnClickListener(v -> showDatePickerDialog(true));
        endDateInput.setOnClickListener(v -> showDatePickerDialog(false));

        // Continue to the next page
        continueButton.setOnClickListener(v -> {
            if (startDate != null && endDate != null) {
                Intent intent = new Intent(StudyPlanDatesActivity.this, StudyPreferencesActivity.class);
                intent.putExtra("startDate", startDate);
                intent.putExtra("endDate", endDate);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please select both start and end dates!", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button functionality
        backButton.setOnClickListener(v -> finish()); // Go back to the previous activity
    }

    private void showDatePickerDialog(boolean isStartDate) {
        Calendar calendar = isStartDate ? startCalendar : endCalendar;
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String selectedDate = sdf.format(calendar.getTime());

                    if (isStartDate) {
                        startDate = selectedDate;
                        startDateInput.setText(startDate);
                        endCalendar.setTime(startCalendar.getTime()); // Ensure end date is after start date
                    } else {
                        if (startDate == null) {
                            Toast.makeText(this, "Please select a start date first", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (calendar.before(startCalendar)) {
                            Toast.makeText(this, "End date cannot be before start date!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        endDate = selectedDate;
                        endDateInput.setText(endDate);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Restrict past dates
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());

        // Restrict end date to be after start date
        if (!isStartDate && startDate != null) {
            datePickerDialog.getDatePicker().setMinDate(startCalendar.getTimeInMillis());
        }

        datePickerDialog.show();
    }
}
