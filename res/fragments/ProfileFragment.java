package com.example.myapplication.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";

    // UI Components
    private TextView userNameText;
    private TextView userAgeText;
    private TextView userGenderText;
    private TextView userWeightText;
    private TextView userHeightText;
    private TextView userGoalText;
    private TextView userActivityLevelText;
    private TextView bmiText;
    private MaterialButton editProfileButton;
    private MaterialCardView profileCard;
    private MaterialCardView statsCard;
    private MaterialCardView goalsCard;

    // Data and Database
    private DatabaseHelper databaseHelper;
    private ExecutorService executorService;
    private Handler mainHandler;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initializeComponents(view);
        setupClickListeners();
        loadUserProfile();

        return view;
    }

    private void initializeComponents(View view) {
        // Initialize UI components
        userNameText = view.findViewById(R.id.user_name_text);
        userAgeText = view.findViewById(R.id.user_age_text);
        userGenderText = view.findViewById(R.id.user_gender_text);
        userWeightText = view.findViewById(R.id.user_weight_text);
        userHeightText = view.findViewById(R.id.user_height_text);
        userGoalText = view.findViewById(R.id.user_goal_text);
        userActivityLevelText = view.findViewById(R.id.user_activity_level_text);
        bmiText = view.findViewById(R.id.bmi_text);
        editProfileButton = view.findViewById(R.id.edit_profile_button);
        profileCard = view.findViewById(R.id.profile_card);
        statsCard = view.findViewById(R.id.stats_card);
        goalsCard = view.findViewById(R.id.goals_card);

        // Initialize database and threading
        if (getActivity() instanceof MainActivity) {
            databaseHelper = ((MainActivity) getActivity()).getDatabaseHelper();
        } else {
            databaseHelper = new DatabaseHelper(getContext());
        }

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void setupClickListeners() {
        if (editProfileButton != null) {
            editProfileButton.setOnClickListener(v -> showEditProfileDialog());
        }

        if (profileCard != null) {
            profileCard.setOnClickListener(v -> showEditProfileDialog());
        }
    }

    private void loadUserProfile() {
        executorService.execute(() -> {
            try {
                List<User> users = databaseHelper.getAllUsers();
                User user = null;

                if (!users.isEmpty()) {
                    user = users.get(0);
                } else {
                    // Create default user if none exists
                    user = new User("John Doe", 25, "Male", 175.0, 70.0, 75.0, "Moderate", "Muscle Gain");
                    databaseHelper.insertUser(user);
                }

                final User finalUser = user;
                mainHandler.post(() -> updateUserProfile(finalUser));

            } catch (Exception e) {
                Log.e(TAG, "Error loading user profile", e);
                mainHandler.post(() -> showErrorMessage("Failed to load profile"));
            }
        });
    }

    private void updateUserProfile(User user) {
        currentUser = user;

        if (userNameText != null) {
            userNameText.setText(user.getName());
        }

        if (userAgeText != null) {
            userAgeText.setText(user.getAge() + " years");
        }

        if (userGenderText != null) {
            userGenderText.setText(user.getGender());
        }

        if (userWeightText != null) {
            userWeightText.setText(String.format("%.1f kg", user.getCurrentWeight()));
        }

        if (userHeightText != null) {
            userHeightText.setText(String.format("%.0f cm", user.getHeight()));
        }

        if (userGoalText != null) {
            userGoalText.setText(user.getFitnessGoal());
        }

        if (userActivityLevelText != null) {
            userActivityLevelText.setText(user.getActivityLevel());
        }

        if (bmiText != null) {
            double bmi = user.getBMI();
            String bmiCategory = getBMICategory(bmi);
            bmiText.setText(String.format("%.1f (%s)", bmi, bmiCategory));
        }
    }

    private String getBMICategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        } else if (bmi < 25.0) {
            return "Normal";
        } else if (bmi < 30.0) {
            return "Overweight";
        } else {
            return "Obese";
        }
    }

    private void showEditProfileDialog() {
        if (currentUser == null) return;

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, container, false);

        EditText nameEdit = dialogView.findViewById(R.id.name_edit);
        EditText ageEdit = dialogView.findViewById(R.id.age_edit);
        Spinner genderSpinner = dialogView.findViewById(R.id.gender_spinner);
        EditText heightEdit = dialogView.findViewById(R.id.height_edit);
        EditText currentWeightEdit = dialogView.findViewById(R.id.current_weight_edit);
        EditText targetWeightEdit = dialogView.findViewById(R.id.target_weight_edit);
        Spinner activityLevelSpinner = dialogView.findViewById(R.id.activity_level_spinner);
        Spinner fitnessGoalSpinner = dialogView.findViewById(R.id.fitness_goal_spinner);

        // Pre-fill current data
        nameEdit.setText(currentUser.getName());
        ageEdit.setText(String.valueOf(currentUser.getAge()));
        heightEdit.setText(String.valueOf(currentUser.getHeight()));
        currentWeightEdit.setText(String.valueOf(currentUser.getCurrentWeight()));
        targetWeightEdit.setText(String.valueOf(currentUser.getTargetWeight()));

        // Setup spinners
        setupSpinners(genderSpinner, activityLevelSpinner, fitnessGoalSpinner);

        // Set current selections
        setSpinnerSelection(genderSpinner, currentUser.getGender());
        setSpinnerSelection(activityLevelSpinner, currentUser.getActivityLevel());
        setSpinnerSelection(fitnessGoalSpinner, currentUser.getFitnessGoal());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Edit Profile")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        String name = nameEdit.getText().toString().trim();
                        int age = Integer.parseInt(ageEdit.getText().toString().trim());
                        String gender = genderSpinner.getSelectedItem().toString();
                        double height = Double.parseDouble(heightEdit.getText().toString().trim());
                        double currentWeight = Double.parseDouble(currentWeightEdit.getText().toString().trim());
                        double targetWeight = Double.parseDouble(targetWeightEdit.getText().toString().trim());
                        String activityLevel = activityLevelSpinner.getSelectedItem().toString();
                        String fitnessGoal = fitnessGoalSpinner.getSelectedItem().toString();

                        // Validate inputs
                        if (name.isEmpty() || age <= 0 || height <= 0 || currentWeight <= 0) {
                            showErrorMessage("Please fill in all fields with valid values");
                            return;
                        }

                        // Update user object
                        currentUser.setName(name);
                        currentUser.setAge(age);
                        currentUser.setGender(gender);
                        currentUser.setHeight(height);
                        currentUser.setCurrentWeight(currentWeight);
                        currentUser.setTargetWeight(targetWeight);
                        currentUser.setActivityLevel(activityLevel);
                        currentUser.setFitnessGoal(fitnessGoal);

                        updateUserInDatabase(currentUser);

                    } catch (NumberFormatException e) {
                        showErrorMessage("Please enter valid numbers for age, height, and weight");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupSpinners(Spinner genderSpinner, Spinner activitySpinner, Spinner goalSpinner) {
        // Gender spinner
        String[] genders = {"Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, genders);
        genderSpinner.setAdapter(genderAdapter);

        // Activity level spinner
        String[] activityLevels = {"Sedentary", "Light", "Moderate", "Active", "Very Active"};
        ArrayAdapter<String> activityAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, activityLevels);
        activitySpinner.setAdapter(activityAdapter);

        // Fitness goal spinner
        String[] fitnessGoals = {"Weight Loss", "Muscle Gain", "Maintenance", "Endurance", "Strength"};
        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, fitnessGoals);
        goalSpinner.setAdapter(goalAdapter);
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void updateUserInDatabase(User user) {
        executorService.execute(() -> {
            try {
                int result = databaseHelper.updateUser(user);

                mainHandler.post(() -> {
                    if (result > 0) {
                        updateUserProfile(user);
                        showSuccessMessage("Profile updated successfully");

                        // Refresh dashboard if it exists
                        refreshDashboard();
                    } else {
                        showErrorMessage("Failed to update profile");
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error updating user profile", e);
                mainHandler.post(() -> showErrorMessage("Failed to update profile"));
            }
        });
    }

    private void refreshDashboard() {
        // Notify MainActivity to refresh dashboard
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refreshFragment("dashboard");
        }
    }

    private void showSuccessMessage(String message) {
        if (getView() != null) {
            Snackbar.make(getView(), message, Snackbar.LENGTH_SHORT).show();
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
        loadUserProfile();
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
            loadUserProfile();
        }
    }
}