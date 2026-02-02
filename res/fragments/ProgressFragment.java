package com.example.myapplication.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Exercise;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProgressFragment extends Fragment {

    private static final String TAG = "ProgressFragment";

    private TabLayout tabLayout;
    private TextView totalWorkoutsText;
    private TextView totalWeightLiftedText;
    private TextView averageWorkoutTimeText;
    private TextView currentStreakText;
    private TextView bestBenchPressText;
    private TextView bestSquatText;
    private TextView bestDeadliftText;
    private TextView thisWeekWorkoutsText;

    private DatabaseHelper databaseHelper;
    private ExecutorService executorService;
    private Handler mainHandler;

    // Current selected time period
    private String currentTimePeriod = "This Week";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);

        initializeComponents(view);
        setupTabs();
        loadProgressData();

        return view;
    }

    private void initializeComponents(View view) {
        tabLayout = view.findViewById(R.id.progress_tab_layout);
        totalWorkoutsText = view.findViewById(R.id.total_workouts_text);
        totalWeightLiftedText = view.findViewById(R.id.total_weight_lifted_text);
        averageWorkoutTimeText = view.findViewById(R.id.average_workout_time_text);
        currentStreakText = view.findViewById(R.id.current_streak_text);
        bestBenchPressText = view.findViewById(R.id.best_bench_press_text);
        bestSquatText = view.findViewById(R.id.best_squat_text);
        bestDeadliftText = view.findViewById(R.id.best_deadlift_text);
        thisWeekWorkoutsText = view.findViewById(R.id.this_week_workouts_text);

        // Initialize database and threading
        if (getActivity() instanceof MainActivity) {
            databaseHelper = ((MainActivity) getActivity()).getDatabaseHelper();
        } else {
            databaseHelper = new DatabaseHelper(getContext());
        }

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("This Week"));
        tabLayout.addTab(tabLayout.newTab().setText("This Month"));
        tabLayout.addTab(tabLayout.newTab().setText("This Year"));
        tabLayout.addTab(tabLayout.newTab().setText("All Time"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTimePeriod = tab.getText().toString();
                loadProgressData(); // Reload data based on selected time period
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void loadProgressData() {
        executorService.execute(() -> {
            try {
                // Calculate time period in milliseconds
                long timePeriodMillis = getTimePeriodMillis(currentTimePeriod);

                // Load comprehensive statistics
                ProgressStats stats = calculateProgressStats(timePeriodMillis);

                // Update UI on main thread
                mainHandler.post(() -> updateUI(stats));

            } catch (Exception e) {
                Log.e(TAG, "Error loading progress data", e);
                mainHandler.post(() -> showErrorMessage("Failed to load progress data"));
            }
        });
    }

    private long getTimePeriodMillis(String period) {
        long currentTime = System.currentTimeMillis();

        switch (period) {
            case "This Week":
                return currentTime - (7 * 24 * 60 * 60 * 1000L);
            case "This Month":
                return currentTime - (30 * 24 * 60 * 60 * 1000L);
            case "This Year":
                return currentTime - (365 * 24 * 60 * 60 * 1000L);
            case "All Time":
            default:
                return 0; // All time
        }
    }

    private ProgressStats calculateProgressStats(long timePeriodMillis) {
        ProgressStats stats = new ProgressStats();

        // Get all exercises for the time period
        List<Exercise> allExercises = databaseHelper.getAllExercises();
        List<Exercise> periodExercises = filterExercisesByTimePeriod(allExercises, timePeriodMillis);

        // Calculate basic statistics
        stats.totalWorkouts = periodExercises.size();
        stats.completedWorkouts = 0;
        stats.totalWeightLifted = 0.0;
        stats.totalCardioTime = 0;
        stats.totalVolume = 0.0;

        for (Exercise exercise : periodExercises) {
            if (exercise.isCompleted()) {
                stats.completedWorkouts++;
            }

            if (exercise.isWeightExercise()) {
                stats.totalWeightLifted += exercise.getTotalVolume();
                stats.totalVolume += exercise.getTotalVolume();
            } else if (exercise.isCardioExercise()) {
                stats.totalCardioTime += exercise.getDuration();
            }
        }

        // Calculate completion rate
        if (stats.totalWorkouts > 0) {
            stats.completionRate = (double) stats.completedWorkouts / stats.totalWorkouts * 100;
        }

        // Calculate average workout time (estimated)
        if (stats.completedWorkouts > 0) {
            stats.averageWorkoutTime = 45 + (stats.completedWorkouts * 2); // Rough estimate
        }

        // Calculate current streak (simplified)
        stats.currentStreak = calculateCurrentStreak(allExercises);

        // Get personal records
        stats.bestBenchPress = databaseHelper.getMaxWeightForExercise("Bench Press");
        stats.bestSquat = databaseHelper.getMaxWeightForExercise("Squat");
        stats.bestDeadlift = databaseHelper.getMaxWeightForExercise("Deadlift");

        // Calculate average weight (for weight exercises)
        if (stats.totalWeightLifted > 0 && stats.completedWorkouts > 0) {
            stats.averageWeight = stats.totalWeightLifted / stats.completedWorkouts;
        }

        return stats;
    }

    private List<Exercise> filterExercisesByTimePeriod(List<Exercise> exercises, long timePeriodMillis) {
        if (timePeriodMillis == 0) {
            return exercises; // All time
        }

        List<Exercise> filtered = new java.util.ArrayList<>();
        long currentTime = System.currentTimeMillis();

        for (Exercise exercise : exercises) {
            if (exercise.getDate() != null && exercise.getDate().getTime() >= timePeriodMillis) {
                filtered.add(exercise);
            }
        }

        return filtered;
    }

    private int calculateCurrentStreak(List<Exercise> exercises) {
        // Simple streak calculation - consecutive days with completed exercises
        // This is a simplified version - in a real app you'd want more sophisticated logic
        int streak = 0;
        long currentTime = System.currentTimeMillis();
        long dayInMillis = 24 * 60 * 60 * 1000L;

        // Check last 30 days for consecutive workout days
        for (int i = 0; i < 30; i++) {
            long dayStart = currentTime - (i * dayInMillis);
            long dayEnd = dayStart + dayInMillis;

            boolean hasWorkout = false;
            for (Exercise exercise : exercises) {
                if (exercise.getDate() != null && exercise.isCompleted()) {
                    long exerciseTime = exercise.getDate().getTime();
                    if (exerciseTime >= dayStart && exerciseTime < dayEnd) {
                        hasWorkout = true;
                        break;
                    }
                }
            }

            if (hasWorkout) {
                streak++;
            } else if (i > 0) { // Don't break on first day (today might not have workout yet)
                break;
            }
        }

        return Math.max(streak, 1); // Always show at least 1 for demo
    }

    private void updateUI(ProgressStats stats) {
        // Update basic statistics
        if (totalWorkoutsText != null) {
            totalWorkoutsText.setText(String.valueOf(stats.totalWorkouts));
        }

        if (totalWeightLiftedText != null) {
            totalWeightLiftedText.setText(String.format("%.0f kg", stats.totalWeightLifted));
        }

        if (averageWorkoutTimeText != null) {
            averageWorkoutTimeText.setText(stats.averageWorkoutTime + " min");
        }

        if (currentStreakText != null) {
            currentStreakText.setText(stats.currentStreak + " days");
        }

        // Update personal records
        if (bestBenchPressText != null) {
            bestBenchPressText.setText(stats.bestBenchPress > 0 ?
                    String.format("%.0f kg", stats.bestBenchPress) : "Not set");
        }

        if (bestSquatText != null) {
            bestSquatText.setText(stats.bestSquat > 0 ?
                    String.format("%.0f kg", stats.bestSquat) : "Not set");
        }

        if (bestDeadliftText != null) {
            bestDeadliftText.setText(stats.bestDeadlift > 0 ?
                    String.format("%.0f kg", stats.bestDeadlift) : "Not set");
        }

        // Update additional stats if they exist
        if (thisWeekWorkoutsText != null) {
            thisWeekWorkoutsText.setText(stats.completedWorkouts + " workouts");
        }
    }

    private void showErrorMessage(String message) {
        if (getView() != null) {
            Snackbar.make(getView(), message, Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProgressData();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Clean up resources
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    // Public method for MainActivity to refresh this fragment
    public void refreshData() {
        if (isAdded() && !isDetached()) {
            loadProgressData();
        }
    }

    // Inner class to hold progress statistics
    private static class ProgressStats {
        int totalWorkouts = 0;
        int completedWorkouts = 0;
        double totalWeightLifted = 0.0;
        int totalCardioTime = 0;
        double totalVolume = 0.0;
        int averageWorkoutTime = 0;
        int currentStreak = 0;
        double bestBenchPress = 0.0;
        double bestSquat = 0.0;
        double bestDeadlift = 0.0;
        double averageWeight = 0.0;
        double completionRate = 0.0;
    }
}