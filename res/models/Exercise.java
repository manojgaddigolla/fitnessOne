package com.example.myapplication.models;

import java.util.Date;
import java.util.UUID;

public class Exercise {
    private String id;
    private String name;
    private String category;
    private int sets;
    private int reps;
    private double weight;
    private int duration; // in minutes
    private String notes;
    private Date date;
    private boolean isCompleted;

    public Exercise() {
        this.id = UUID.randomUUID().toString();
        this.date = new Date();
        this.isCompleted = false;
    }

    public Exercise(String name, String category, int sets, int reps, double weight) {
        this();
        this.name = name;
        this.category = category;
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
    }

    public Exercise(String name, String category, int duration) {
        this();
        this.name = name;
        this.category = category;
        this.duration = duration;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public double getWeight() {
        return weight;
    }

    public int getDuration() {
        return duration;
    }

    public String getNotes() {
        return notes;
    }

    public Date getDate() {
        return date;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
    }

    // Helper methods
    public boolean isWeightExercise() {
        return weight > 0 && sets > 0 && reps > 0;
    }

    public boolean isCardioExercise() {
        return duration > 0;
    }

    public double getTotalVolume() {
        if (isWeightExercise()) {
            return sets * reps * weight;
        }
        return 0;
    }

    @Override
    public String toString() {
        if (isWeightExercise()) {
            return name + " - " + sets + " sets x " + reps + " reps @ " + weight + "kg";
        } else if (isCardioExercise()) {
            return name + " - " + duration + " minutes";
        }
        return name;
    }
}