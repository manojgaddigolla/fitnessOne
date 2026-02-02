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
import android.widget.Toast;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.adapters.ExerciseAdapter;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Exercise;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExercisesFragment extends Fragment {

    private static final String TAG = "ExercisesFragment";

    private RecyclerView exercisesRecyclerView;
    private FloatingActionButton addExerciseFab;
    private ExerciseAdapter exerciseAdapter;
    private List<Exercise> exerciseList;
    private DatabaseHelper databaseHelper;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_exercises, container, false);

        initializeComponents(view);
        setupRecyclerView();
        setupClickListeners();
        loadExercises();

        return view;
    }

    private void initializeComponents(View view) {
        exercisesRecyclerView = view.findViewById(R.id.exercises_recycler_view);
        addExerciseFab = view.findViewById(R.id.add_exercise_fab);

        exerciseList = new ArrayList<>();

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
        exerciseAdapter = new ExerciseAdapter(exerciseList, this::onExerciseClick, this::onExerciseLongClick);
        exercisesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        exercisesRecyclerView.setAdapter(exerciseAdapter);
    }

    private void setupClickListeners() {
        addExerciseFab.setOnClickListener(v -> showAddExerciseDialog());
    }

    private void loadExercises() {
        executorService.execute(() -> {
            try {
                List<Exercise> exercises = databaseHelper.getAllExercises();

                mainHandler.post(() -> {
                    exerciseList.clear();
                    exerciseList.addAll(exercises);
                    exerciseAdapter.notifyDataSetChanged();
                });

            } catch (Exception e) {
                Log.e(TAG, "Error loading exercises", e);
                mainHandler.post(() -> showErrorMessage("Failed to load exercises"));
            }
        });
    }

    private void showAddExerciseDialog() {
        showExerciseDialog(null);
    }

    private void showExerciseDialog(Exercise existingExercise) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_exercise, null);

        EditText exerciseNameEdit = dialogView.findViewById(R.id.exercise_name_edit);
        Spinner categorySpinner = dialogView.findViewById(R.id.category_spinner);
        EditText setsEdit = dialogView.findViewById(R.id.sets_edit);
        EditText repsEdit = dialogView.findViewById(R.id.reps_edit);
        EditText weightEdit = dialogView.findViewById(R.id.weight_edit);
        EditText durationEdit = dialogView.findViewById(R.id.duration_edit);
        EditText notesEdit = dialogView.findViewById(R.id.notes_edit);

        // Setup category spinner
        String[] categories = {"Chest", "Back", "Shoulders", "Arms", "Legs", "Core", "Cardio", "Full Body"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, categories);
        categorySpinner.setAdapter(adapter);

        // Pre-fill data if editing
        String dialogTitle = "Add Exercise";
        if (existingExercise != null) {
            dialogTitle = "Edit Exercise";
            exerciseNameEdit.setText(existingExercise.getName());

            // Set spinner selection
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(existingExercise.getCategory())) {
                    categorySpinner.setSelection(i);
                    break;
                }
            }

            if (existingExercise.getSets() > 0) {
                setsEdit.setText(String.valueOf(existingExercise.getSets()));
            }
            if (existingExercise.getReps() > 0) {
                repsEdit.setText(String.valueOf(existingExercise.getReps()));
            }
            if (existingExercise.getWeight() > 0) {
                weightEdit.setText(String.valueOf(existingExercise.getWeight()));
            }
            if (existingExercise.getDuration() > 0) {
                durationEdit.setText(String.valueOf(existingExercise.getDuration()));
            }
            if (existingExercise.getNotes() != null) {
                notesEdit.setText(existingExercise.getNotes());
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(dialogTitle)
                .setView(dialogView)
                .setPositiveButton(existingExercise == null ? "Add" : "Update", (dialog, which) -> {
                    String name = exerciseNameEdit.getText().toString().trim();
                    if (name.isEmpty()) {
                        showErrorMessage("Exercise name is required");
                        return;
                    }

                    String category = categorySpinner.getSelectedItem().toString();
                    String setsStr = setsEdit.getText().toString().trim();
                    String repsStr = repsEdit.getText().toString().trim();
                    String weightStr = weightEdit.getText().toString().trim();
                    String durationStr = durationEdit.getText().toString().trim();
                    String notes = notesEdit.getText().toString().trim();

                    Exercise exercise = existingExercise != null ? existingExercise : new Exercise();
                    exercise.setName(name);
                    exercise.setCategory(category);
                    exercise.setNotes(notes.isEmpty() ? null : notes);

                    // Handle weight vs cardio exercise
                    if (!durationStr.isEmpty()) {
                        // Cardio exercise
                        exercise.setDuration(Integer.parseInt(durationStr));
                        exercise.setSets(0);
                        exercise.setReps(0);
                        exercise.setWeight(0);
                    } else {
                        // Weight exercise
                        exercise.setSets(!setsStr.isEmpty() ? Integer.parseInt(setsStr) : 0);
                        exercise.setReps(!repsStr.isEmpty() ? Integer.parseInt(repsStr) : 0);
                        exercise.setWeight(!weightStr.isEmpty() ? Double.parseDouble(weightStr) : 0);
                        exercise.setDuration(0);
                    }

                    if (existingExercise == null) {
                        addExercise(exercise);
                    } else {
                        updateExercise(exercise);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addExercise(Exercise exercise) {
        executorService.execute(() -> {
            try {
                long result = databaseHelper.insertExercise(exercise);

                mainHandler.post(() -> {
                    if (result > 0) {
                        exerciseList.add(0, exercise);
                        exerciseAdapter.notifyItemInserted(0);
                        exercisesRecyclerView.scrollToPosition(0);
                        showSuccessMessage("Exercise added successfully");

                        // Refresh dashboard if it exists
                        refreshDashboard();
                    } else {
                        showErrorMessage("Failed to add exercise");
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error adding exercise", e);
                mainHandler.post(() -> showErrorMessage("Failed to add exercise"));
            }
        });
    }

    private void updateExercise(Exercise exercise) {
        executorService.execute(() -> {
            try {
                int result = databaseHelper.updateExercise(exercise);

                mainHandler.post(() -> {
                    if (result > 0) {
                        // Find and update the exercise in the list
                        for (int i = 0; i < exerciseList.size(); i++) {
                            if (exerciseList.get(i).getId().equals(exercise.getId())) {
                                exerciseList.set(i, exercise);
                                exerciseAdapter.notifyItemChanged(i);
                                break;
                            }
                        }
                        showSuccessMessage("Exercise updated successfully");
                        refreshDashboard();
                    } else {
                        showErrorMessage("Failed to update exercise");
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error updating exercise", e);
                mainHandler.post(() -> showErrorMessage("Failed to update exercise"));
            }
        });
    }

    private void onExerciseClick(Exercise exercise) {
        // Toggle completion status
        exercise.setCompleted(!exercise.isCompleted());
        updateExercise(exercise);
    }

    private void onExerciseLongClick(Exercise exercise) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Exercise Options")
                .setItems(new String[]{"Edit", "Duplicate", "Delete"}, (dialog, which) -> {
                    switch (which) {
                        case 0: // Edit
                            showExerciseDialog(exercise);
                            break;
                        case 1: // Duplicate
                            duplicateExercise(exercise);
                            break;
                        case 2: // Delete
                            showDeleteConfirmation(exercise);
                            break;
                    }
                })
                .show();
    }

    private void duplicateExercise(Exercise original) {
        Exercise duplicate = new Exercise();
        duplicate.setName(original.getName() + " (Copy)");
        duplicate.setCategory(original.getCategory());
        duplicate.setSets(original.getSets());
        duplicate.setReps(original.getReps());
        duplicate.setWeight(original.getWeight());
        duplicate.setDuration(original.getDuration());
        duplicate.setNotes(original.getNotes());
        duplicate.setCompleted(false);

        addExercise(duplicate);
    }

    private void showDeleteConfirmation(Exercise exercise) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Exercise")
                .setMessage("Are you sure you want to delete \"" + exercise.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> deleteExercise(exercise))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteExercise(Exercise exercise) {
        executorService.execute(() -> {
            try {
                int result = databaseHelper.deleteExercise(exercise.getId());

                mainHandler.post(() -> {
                    if (result > 0) {
                        int position = exerciseList.indexOf(exercise);
                        if (position != -1) {
                            exerciseList.remove(position);
                            exerciseAdapter.notifyItemRemoved(position);
                        }
                        showSuccessMessage("Exercise deleted successfully");
                        refreshDashboard();
                    } else {
                        showErrorMessage("Failed to delete exercise");
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error deleting exercise", e);
                mainHandler.post(() -> showErrorMessage("Failed to delete exercise"));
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
        loadExercises();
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
            loadExercises();
        }
    }
}