package com.example.myapplication.models;

import java.util.Date;

public class ContestParticipant {
    private String userId;
    private String userName;
    private String userAvatarUrl;
    private double score;
    private int ranking;
    private Date joinedDate;
    private Date lastActivityDate;
    private boolean isActive;

    public ContestParticipant() {
        this.joinedDate = new Date();
        this.isActive = true;
        this.ranking = 0;
        this.score = 0;
    }

    public ContestParticipant(String userId, String userName) {
        this();
        this.userId = userId;
        this.userName = userName;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserAvatarUrl() {
        return userAvatarUrl;
    }

    public double getScore() {
        return score;
    }

    public int getRanking() {
        return ranking;
    }

    public Date getJoinedDate() {
        return joinedDate;
    }

    public Date getLastActivityDate() {
        return lastActivityDate;
    }

    public boolean isActive() {
        return isActive;
    }

    // Setters
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setUserAvatarUrl(String userAvatarUrl) {
        this.userAvatarUrl = userAvatarUrl;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }

    public void setJoinedDate(Date joinedDate) {
        this.joinedDate = joinedDate;
    }

    public void setLastActivityDate(Date lastActivityDate) {
        this.lastActivityDate = lastActivityDate;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    // Helper methods
    public void addToScore(double points) {
        this.score += points;
        this.lastActivityDate = new Date();
    }

    public void updateActivity() {
        this.lastActivityDate = new Date();
    }

    public String getRankingDisplay() {
        if (ranking <= 0) return "-";

        switch (ranking) {
            case 1:
                return "🥇 1st";
            case 2:
                return "🥈 2nd";
            case 3:
                return "🥉 3rd";
            default:
                return "#" + ranking;
        }
    }

    public String getScoreDisplay() {
        if (score == (int) score) {
            return String.valueOf((int) score);
        } else {
            return String.format("%.1f", score);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ContestParticipant that = (ContestParticipant) obj;
        return userId != null ? userId.equals(that.userId) : that.userId == null;
    }

    @Override
    public int hashCode() {
        return userId != null ? userId.hashCode() : 0;
    }

    @Override
    public String toString() {
        return userName + " (Score: " + getScoreDisplay() + ", Rank: " + getRankingDisplay() + ")";
    }
}