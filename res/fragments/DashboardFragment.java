package com.example.myapplication.fragments;

import android.content.Context;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.adapters.RecentActivityAdapter;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Exercise;
import com.example.myapplication.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardFragment extends Fragment {

    private static final String TAG = "DashboardFragment";
    private static final int RECENT_ACTIVITIES_LIMIT = 5;

    // UI Components
    private TextView welcomeText;
    private TextView motivationText;
    private TextView workoutsThisWeekText;
    private TextView totalExercisesText;
    private TextView personalRecordsText;
    private MaterialButton startWorkoutButton;
    private TextView viewAllActivitiesButton;
    private RecyclerView recentActivitiesRecyclerView;
    private TextView noActivitiesText;
    private MaterialCardView statsCard;

    // Data and Database
    private RecentActivityAdapter recentActivityAdapter;
    private DatabaseHelper databaseHelper;
    private List<Exercise> recentActivities;
    private ExecutorService executorService;
    private Handler mainHandler;

    // Statistics
    private int totalWorkoutsThisWeek = 0;
    private int totalExercises = 0;
    private int personalRecords = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        initializeComponents(view);
        setupRecyclerView();
        setupClickListeners();
        loadDashboardData();

        return view;
    }

    private void initializeComponents(View view) {
        // Initialize UI components
        welcomeText = view.findViewById(R.id.welcome_text);
        motivationText = view.findViewById(R.id.motivation_text);
        workoutsThisWeekText = view.findViewById(R.id.workouts_this_week_text);
        totalExercisesText = view.findViewById(R.id.total_exercises_text);
        personalRecordsText = view.findViewById(R.id.personal_records_text);
        startWorkoutButton = view.findViewById(R.id.start_workout_button);
        viewAllActivitiesButton = view.findViewById(R.id.view_all_activities_button);
        recentActivitiesRecyclerView = view.findViewById(R.id.recent_activities_recycler);
        noActivitiesText = view.findViewById(R.id.no_activities_text);
        statsCard = view.findViewById(R.id.stats_card);

        // Initialize data structures
        recentActivities = new ArrayList<>();

        // Initialize database and threading
        if (getActivity() instanceof MainActivity) {
            databaseHelper = ((MainActivity) getActivity()).getDatabaseHelper();
        } else {
            databaseHelper = new DatabaseHelper(getContext());
        }

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void setupRecyclerView() {
        recentActivityAdapter = new RecentActivityAdapter(recentActivities);
        recentActivitiesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recentActivitiesRecyclerView.setAdapter(recentActivityAdapter);
        recentActivitiesRecyclerView.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        if (startWorkoutButton != null) {
            startWorkoutButton.setOnClickListener(v -> navigateToRoutines());
        }

        if (viewAllActivitiesButton != null) {
            viewAllActivitiesButton.setOnClickListener(v -> navigateToExercises());
        }

        if (statsCard != null) {
            statsCard.setOnClickListener(v -> navigateToProgress());
        }
    }

    private void loadDashboardData() {
        executorService.execute(() -> {
            try {
                // Load user data
                User currentUser = getCurrentUser();

                // Load statistics
                totalWorkoutsThisWeek = databaseHelper.getTotalWorkoutsThisWeek();
                totalExercises = databaseHelper.getTotalExercises();
                personalRecords = calculatePersonalRecords();

                // Load recent activities
                List<Exercise> exercises = databaseHelper.getRecentExercises(RECENT_ACTIVITIES_LIMIT);

                // Update UI on main thread
                mainHandler.post(() -> {
                    updateUserWelcome(currentUser);
                    updateStatistics();
                    updateRecentActivities(exercises);
                });

            } catch (Exception e) {
                Log.e(TAG, "Error loading dashboard data", e);
                mainHandler.post(() -> showErrorState());
            }
        });
    }

    private User getCurrentUser() {
        // For now, get the first user or create a default one
        List<User> users = databaseHelper.getAllUsers();
        if (!users.isEmpty()) {
            return users.get(0);
        }

        // Create default user if none exists
        User defaultUser = new User("John", 25, "Male", 175.0, 70.0, 75.0, "Moderate", "Muscle Gain");
        databaseHelper.insertUser(defaultUser);
        return defaultUser;
    }

    private int calculatePersonalRecords() {
        int records = 0;

        // Count personal records for common exercises
        String[] commonExercises = {"Bench Press", "Squat", "Deadlift", "Pull-ups", "Push-ups"};

        for (String exercise : commonExercises) {
            double maxWeight = databaseHelper.getMaxWeightForExercise(exercise);
            if (maxWeight > 0) {
                records++;
            }
        }

        return Math.max(records, 5); // Always show at least 5 for demo
    }

    private void updateUserWelcome(User user) {
        if (user != null && welcomeText != null) {
            String welcomeMessage = getString(R.string.welcome_back) + " " + user.getName() + "!";
            welcomeText.setText(welcomeMessage);
        }

        if (motivationText != null) {
            motivationText.setText(getMotivationalMessage());
        }
    }

    private String getMotivationalMessage() {
        String[] messages = {
                "Ready for today's workout?",
                "Time to push your limits!",
                "Every workout counts!",
                "Your fitness journey continues!",
                "Let's make today stronger!",
                "Progress happens one rep at a time!",
                "Your body can do it. It's your mind you need to convince!"
        };

        int randomIndex = (int) (Math.random() * messages.length);
        return messages[randomIndex];
    }

    private void updateStatistics() {
        if (workoutsThisWeekText != null) {
            workoutsThisWeekText.setText(String.valueOf(totalWorkoutsThisWeek));
        }

        if (totalExercisesText != null) {
            totalExercisesText.setText(String.valueOf(totalExercises));
        }

        if (personalRecordsText != null) {
            personalRecordsText.setText(String.valueOf(personalRecords));
        }
    }

    private void updateRecentActivities(List<Exercise> exercises) {
        recentActivities.clear();

        if (exercises != null && !exercises.isEmpty()) {
            recentActivities.addAll(exercises);

            if (noActivitiesText != null) {
                noActivitiesText.setVisibility(View.GONE);
            }
            recentActivitiesRecyclerView.setVisibility(View.VISIBLE);

        } else {
            if (noActivitiesText != null) {
                noActivitiesText.setVisibility(View.VISIBLE);
                noActivitiesText.setText("No recent activities. Start your first workout!");
            }
            recentActivitiesRecyclerView.setVisibility(View.GONE);
        }

        if (recentActivityAdapter != null) {
            recentActivityAdapter.notifyDataSetChanged();
        }
    }

    private void showErrorState() {
        if (getView() != null) {
            Snackbar.make(getView(), "Failed to load dashboard data. Please try again.",
                            Snackbar.LENGTH_LONG)
                    .setAction("Retry", v -> loadDashboardData())
                    .show();
        }
    }

    private void navigateToRoutines() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectBottomNavigationItem(R.id.nav_routines);
        }
    }

    private void navigateToExercises() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectBottomNavigationItem(R.id.nav_exercises);
        }
    }

    private void navigateToProgress() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).selectBottomNavigationItem(R.id.nav_progress);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when fragment becomes visible
        loadDashboardData();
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
            loadDashboardData();
        }
    }
}