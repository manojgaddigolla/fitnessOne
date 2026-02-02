package com.example.myapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapters.RoutineAdapter;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Routine;
import com.example.myapplication.models.Exercise;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class RoutinesFragment extends Fragment {

    private RecyclerView routinesRecyclerView;
    private FloatingActionButton addRoutineFab;
    private RoutineAdapter routineAdapter;
    private List<Routine> routineList;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_routines, container, false);

        initializeViews(view);
        setupRecyclerView();
        loadRoutines();
        setupClickListeners();

        return view;
    }

    private void initializeViews(View view) {
        routinesRecyclerView = view.findViewById(R.id.routines_recycler_view);
        addRoutineFab = view.findViewById(R.id.add_routine_fab);
        databaseHelper = new DatabaseHelper(getContext());
        routineList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        routineAdapter = new RoutineAdapter(routineList, this::onRoutineClick, this::onRoutineLongClick);
        routinesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        routinesRecyclerView.setAdapter(routineAdapter);
    }

    private void loadRoutines() {
        // Load routines from database
        addSampleRoutines();
    }

    private void addSampleRoutines() {
        routineList.clear();

        // Sample Upper Body Routine
        Routine upperBodyRoutine = new Routine("Upper Body Workout", "Focus on chest, back, and arms");
        upperBodyRoutine.addExercise(new Exercise("Bench Press", "Chest", 3, 10, 60.0));
        upperBodyRoutine.addExercise(new Exercise("Pull-ups", "Back", 3, 8, 0));
        upperBodyRoutine.addExercise(new Exercise("Shoulder Press", "Shoulders", 3, 12, 20.0));
        upperBodyRoutine.setDifficulty("Intermediate");
        routineList.add(upperBodyRoutine);

        // Sample Lower Body Routine
        Routine lowerBodyRoutine = new Routine("Lower Body Power", "Leg and glute focused workout");
        lowerBodyRoutine.addExercise(new Exercise("Squats", "Legs", 4, 12, 80.0));
        lowerBodyRoutine.addExercise(new Exercise("Deadlifts", "Legs", 3, 8, 100.0));
        lowerBodyRoutine.addExercise(new Exercise("Lunges", "Legs", 3, 10, 40.0));
        lowerBodyRoutine.setDifficulty("Advanced");
        routineList.add(lowerBodyRoutine);

        // Sample Cardio Routine
        Routine cardioRoutine = new Routine("Cardio Blast", "High intensity cardio workout");
        cardioRoutine.addExercise(new Exercise("Running", "Cardio", 20));
        cardioRoutine.addExercise(new Exercise("Burpees", "Full Body", 3, 15, 0));
        cardioRoutine.addExercise(new Exercise("Jump Rope", "Cardio", 10));
        cardioRoutine.setDifficulty("Beginner");
        routineList.add(cardioRoutine);

        if (routineAdapter != null) {
            routineAdapter.notifyDataSetChanged();
        }
    }

    private void setupClickListeners() {
        addRoutineFab.setOnClickListener(v -> showAddRoutineDialog());
    }

    private void showAddRoutineDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_routine, null);

        EditText routineNameEdit = dialogView.findViewById(R.id.routine_name_edit);
        EditText routineDescriptionEdit = dialogView.findViewById(R.id.routine_description_edit);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Create Routine")
                .setView(dialogView)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = routineNameEdit.getText().toString().trim();
                    String description = routineDescriptionEdit.getText().toString().trim();

                    if (!name.isEmpty()) {
                        Routine routine = new Routine(name, description);
                        addRoutine(routine);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addRoutine(Routine routine) {
        routineList.add(0, routine);
        routineAdapter.notifyItemInserted(0);
        routinesRecyclerView.scrollToPosition(0);
    }

    private void onRoutineClick(Routine routine) {
        // Start routine or navigate to routine details
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Start Routine")
                .setMessage("Do you want to start '" + routine.getName() + "'?")
                .setPositiveButton("Start", (dialog, which) -> {
                    startRoutine(routine);
                })
                .setNegativeButton("View Details", (dialog, which) -> {
                    showRoutineDetails(routine);
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void onRoutineLongClick(Routine routine) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Routine Options")
                .setItems(new String[]{"Edit", "Duplicate", "Delete"}, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            editRoutine(routine);
                            break;
                        case 1:
                            duplicateRoutine(routine);
                            break;
                        case 2:
                            deleteRoutine(routine);
                            break;
                    }
                })
                .show();
    }

    private void startRoutine(Routine routine) {
        routine.markAsUsed();
        // Navigate to workout session or update UI
        // This could start a workout timer and track progress
    }

    private void showRoutineDetails(Routine routine) {
        StringBuilder details = new StringBuilder();
        details.append("Description: ").append(routine.getDescription()).append("\n\n");
        details.append("Exercises (").append(routine.getExerciseCount()).append("):\n");

        for (Exercise exercise : routine.getExercises()) {
            details.append("• ").append(exercise.toString()).append("\n");
        }

        details.append("\nEstimated Duration: ").append(routine.getEstimatedDuration()).append(" minutes");
        details.append("\nDifficulty: ").append(routine.getDifficulty());
        details.append("\nTimes Used: ").append(routine.getTimesUsed());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(routine.getName())
                .setMessage(details.toString())
                .setPositiveButton("Close", null)
                .show();
    }

    private void editRoutine(Routine routine) {
        // Implementation for editing routine
        showAddRoutineDialog(); // For now, show add dialog (can be enhanced)
    }

    private void duplicateRoutine(Routine routine) {
        Routine duplicate = new Routine(routine.getName() + " (Copy)", routine.getDescription());
        duplicate.setDifficulty(routine.getDifficulty());

        // Copy exercises
        for (Exercise exercise : routine.getExercises()) {
            Exercise exerciseCopy = new Exercise();
            exerciseCopy.setName(exercise.getName());
            exerciseCopy.setCategory(exercise.getCategory());
            exerciseCopy.setSets(exercise.getSets());
            exerciseCopy.setReps(exercise.getReps());
            exerciseCopy.setWeight(exercise.getWeight());
            exerciseCopy.setDuration(exercise.getDuration());
            exerciseCopy.setNotes(exercise.getNotes());
            duplicate.addExercise(exerciseCopy);
        }

        addRoutine(duplicate);
    }

    private void deleteRoutine(Routine routine) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Routine")
                .setMessage("Are you sure you want to delete '" + routine.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int position = routineList.indexOf(routine);
                    if (position != -1) {
                        routineList.remove(position);
                        routineAdapter.notifyItemRemoved(position);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRoutines();
    }
}