package com.example.myapplication.models;

import java.util.UUID;

public class User {
    private String id;
    private String name;
    private int age;
    private String gender;
    private double height; // in cm
    private double currentWeight; // in kg
    private double targetWeight; // in kg
    private String activityLevel;
    private String fitnessGoal;
    private String profileImagePath;

    public User() {
        this.id = UUID.randomUUID().toString();
    }

    public User(String name, int age, String gender, double height, double currentWeight,
                double targetWeight, String activityLevel, String fitnessGoal) {
        this();
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.currentWeight = currentWeight;
        this.targetWeight = targetWeight;
        this.activityLevel = activityLevel;
        this.fitnessGoal = fitnessGoal;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public double getHeight() {
        return height;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public double getTargetWeight() {
        return targetWeight;
    }

    public String getActivityLevel() {
        return activityLevel;
    }

    public String getFitnessGoal() {
        return fitnessGoal;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }

    public void setTargetWeight(double targetWeight) {
        this.targetWeight = targetWeight;
    }

    public void setActivityLevel(String activityLevel) {
        this.activityLevel = activityLevel;
    }

    public void setFitnessGoal(String fitnessGoal) {
        this.fitnessGoal = fitnessGoal;
    }

    public void setProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    // Helper method to calculate BMI
    public double getBMI() {
        if (height <= 0 || currentWeight <= 0) return 0;
        double heightInMeters = height / 100.0;
        return currentWeight / (heightInMeters * heightInMeters);
    }
}