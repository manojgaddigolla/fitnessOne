package com.example.myapplication.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Routine {
    private String id;
    private String name;
    private String description;
    private List<Exercise> exercises;
    private Date createdDate;
    private Date lastUsedDate;
    private int timesUsed;
    private boolean isTemplate;
    private String difficulty; // Beginner, Intermediate, Advanced
    private int estimatedDuration; // in minutes

    public Routine() {
        this.id = UUID.randomUUID().toString();
        this.exercises = new ArrayList<>();
        this.createdDate = new Date();
        this.timesUsed = 0;
        this.isTemplate = false;
    }

    public Routine(String name, String description) {
        this();
        this.name = name;
        this.description = description;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<Exercise> getExercises() {
        return exercises;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public Date getLastUsedDate() {
        return lastUsedDate;
    }

    public int getTimesUsed() {
        return timesUsed;
    }

    public boolean isTemplate() {
        return isTemplate;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getEstimatedDuration() {
        return estimatedDuration;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setExercises(List<Exercise> exercises) {
        this.exercises = exercises;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public void setLastUsedDate(Date lastUsedDate) {
        this.lastUsedDate = lastUsedDate;
    }

    public void setTimesUsed(int timesUsed) {
        this.timesUsed = timesUsed;
    }

    public void setTemplate(boolean template) {
        this.isTemplate = template;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setEstimatedDuration(int estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    // Helper methods
    public void addExercise(Exercise exercise) {
        if (exercises == null) {
            exercises = new ArrayList<>();
        }
        exercises.add(exercise);
        updateEstimatedDuration();
    }

    public void removeExercise(Exercise exercise) {
        if (exercises != null) {
            exercises.remove(exercise);
            updateEstimatedDuration();
        }
    }

    public void removeExercise(int index) {
        if (exercises != null && index >= 0 && index < exercises.size()) {
            exercises.remove(index);
            updateEstimatedDuration();
        }
    }

    public int getExerciseCount() {
        return exercises != null ? exercises.size() : 0;
    }

    public void markAsUsed() {
        this.timesUsed++;
        this.lastUsedDate = new Date();
    }

    private void updateEstimatedDuration() {
        if (exercises == null || exercises.isEmpty()) {
            estimatedDuration = 0;
            return;
        }

        int totalDuration = 0;
        for (Exercise exercise : exercises) {
            if (exercise.isCardioExercise()) {
                totalDuration += exercise.getDuration();
            } else if (exercise.isWeightExercise()) {
                // Estimate 2 minutes per set for weight exercises
                totalDuration += exercise.getSets() * 2;
            } else {
                // Default 5 minutes for unknown exercises
                totalDuration += 5;
            }
        }
        // Add 5 minutes for rest between exercises
        totalDuration += (exercises.size() - 1) * 5;
        this.estimatedDuration = totalDuration;
    }

    public List<String> getTargetedMuscleGroups() {
        List<String> muscleGroups = new ArrayList<>();
        if (exercises != null) {
            for (Exercise exercise : exercises) {
                String category = exercise.getCategory();
                if (category != null && !muscleGroups.contains(category)) {
                    muscleGroups.add(category);
                }
            }
        }
        return muscleGroups;
    }

    @Override
    public String toString() {
        return name + " (" + getExerciseCount() + " exercises, " + estimatedDuration + " min)";
    }
}