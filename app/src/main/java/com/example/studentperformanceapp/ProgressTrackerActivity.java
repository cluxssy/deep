package com.example.studentperformanceapp;

import android.graphics.Color;
import android.os.Bundle;
import android.text.style.ForegroundColorSpan;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.view.MenuItem;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;

public class ProgressTrackerActivity extends AppCompatActivity {

    private MaterialCalendarView calendarView;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress_tracker);

        Toolbar toolbar = findViewById(R.id.toolbar_progress);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        calendarView = findViewById(R.id.calendarView);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        fetchPerformanceHistory();

        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            // You can add logic here to show details for the clicked date
            Toast.makeText(this, "Selected: " + date.getDate(), Toast.LENGTH_SHORT).show();
        });
    }

    private void fetchPerformanceHistory() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }
        String currentUserId = user.getUid();
        String appId = "default-app-id"; // As used in your original code

        db.collection(String.format("artifacts/%s/users/%s/performance_history", appId, currentUserId))
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        HashSet<CalendarDay> goodDays = new HashSet<>();
                        HashSet<CalendarDay> poorDays = new HashSet<>();

                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            String dateStr = doc.getString("date");
                            String performance = doc.getString("performance");
                            if (dateStr != null && performance != null) {
                                try {
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                    Date date = sdf.parse(dateStr);
                                    CalendarDay day = CalendarDay.from(date);

                                    if ("Good".equals(performance)) {
                                        goodDays.add(day);
                                    } else {
                                        poorDays.add(day);
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        // Apply decorators to the calendar
                        calendarView.addDecorator(new EventDecorator(Color.parseColor("#4CAF50"), goodDays));
                        calendarView.addDecorator(new EventDecorator(Color.parseColor("#F44336"), poorDays));
                    }
                });
    }

    // Helper class to color the calendar days
    private static class EventDecorator implements DayViewDecorator {
        private final int color;
        private final HashSet<CalendarDay> dates;

        public EventDecorator(int color, Collection<CalendarDay> dates) {
            this.color = color;
            this.dates = new HashSet<>(dates);
        }

        @Override
        public boolean shouldDecorate(CalendarDay day) {
            return dates.contains(day);
        }

        @Override
        public void decorate(DayViewFacade view) {
            view.addSpan(new ForegroundColorSpan(color));
            // You can also add background colors, dots, etc.
            // view.setBackgroundDrawable(new ColorDrawable(color));
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}