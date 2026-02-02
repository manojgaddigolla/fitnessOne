package com.example.myapplication.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Contest {
    private String id;
    private String name;
    private String description;
    private ContestType type;
    private Date startDate;
    private Date endDate;
    private String prize;
    private List<ContestParticipant> participants;
    private ContestMetric metric;
    private boolean isActive;
    private String imageUrl;

    public enum ContestType {
        WEEKLY, BIWEEKLY, MONTHLY
    }

    public enum ContestMetric {
        TOTAL_WORKOUTS,
        TOTAL_EXERCISES,
        TOTAL_WEIGHT_LIFTED,
        TOTAL_DURATION,
        CONSISTENCY_STREAK
    }

    public Contest() {
        this.id = UUID.randomUUID().toString();
        this.participants = new ArrayList<>();
        this.isActive = true;
        this.startDate = new Date();
    }

    public Contest(String name, String description, ContestType type, ContestMetric metric) {
        this();
        this.name = name;
        this.description = description;
        this.type = type;
        this.metric = metric;
        calculateEndDate();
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

    public ContestType getType() {
        return type;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public String getPrize() {
        return prize;
    }

    public List<ContestParticipant> getParticipants() {
        return participants;
    }

    public ContestMetric getMetric() {
        return metric;
    }

    public boolean isActive() {
        return isActive;
    }

    public String getImageUrl() {
        return imageUrl;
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

    public void setType(ContestType type) {
        this.type = type;
        calculateEndDate();
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
        calculateEndDate();
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public void setPrize(String prize) {
        this.prize = prize;
    }

    public void setParticipants(List<ContestParticipant> participants) {
        this.participants = participants;
    }

    public void setMetric(ContestMetric metric) {
        this.metric = metric;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Helper methods
    private void calculateEndDate() {
        if (startDate == null || type == null) return;

        long startTime = startDate.getTime();
        long durationMillis;

        switch (type) {
            case WEEKLY:
                durationMillis = 7L * 24 * 60 * 60 * 1000; // 7 days
                break;
            case BIWEEKLY:
                durationMillis = 14L * 24 * 60 * 60 * 1000; // 14 days
                break;
            case MONTHLY:
                durationMillis = 30L * 24 * 60 * 60 * 1000; // 30 days
                break;
            default:
                durationMillis = 7L * 24 * 60 * 60 * 1000;
        }

        this.endDate = new Date(startTime + durationMillis);
    }

    public void addParticipant(ContestParticipant participant) {
        if (participants == null) {
            participants = new ArrayList<>();
        }
        if (!participants.contains(participant)) {
            participants.add(participant);
        }
    }

    public void removeParticipant(ContestParticipant participant) {
        if (participants != null) {
            participants.remove(participant);
        }
    }

    public int getParticipantCount() {
        return participants != null ? participants.size() : 0;
    }

    public boolean isExpired() {
        return endDate != null && new Date().after(endDate);
    }

    public long getDaysRemaining() {
        if (endDate == null) return 0;
        long diff = endDate.getTime() - new Date().getTime();
        return Math.max(0, diff / (24 * 60 * 60 * 1000));
    }

    public String getTypeDisplayName() {
        switch (type) {
            case WEEKLY:
                return "Weekly Contest";
            case BIWEEKLY:
                return "Bi-Weekly Contest";
            case MONTHLY:
                return "Monthly Contest";
            default:
                return "Contest";
        }
    }

    public String getMetricDisplayName() {
        switch (metric) {
            case TOTAL_WORKOUTS:
                return "Total Workouts";
            case TOTAL_EXERCISES:
                return "Total Exercises";
            case TOTAL_WEIGHT_LIFTED:
                return "Total Weight Lifted";
            case TOTAL_DURATION:
                return "Total Workout Duration";
            case CONSISTENCY_STREAK:
                return "Consistency Streak";
            default:
                return "Score";
        }
    }

    public List<ContestParticipant> getLeaderboard() {
        if (participants == null) return new ArrayList<>();

        List<ContestParticipant> leaderboard = new ArrayList<>(participants);
        leaderboard.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));

        // Update rankings
        for (int i = 0; i < leaderboard.size(); i++) {
            leaderboard.get(i).setRanking(i + 1);
        }

        return leaderboard;
    }

    public ContestParticipant findParticipant(String userId) {
        if (participants == null) return null;
        for (ContestParticipant participant : participants) {
            if (participant.getUserId().equals(userId)) {
                return participant;
            }
        }
        return null;
    }
}