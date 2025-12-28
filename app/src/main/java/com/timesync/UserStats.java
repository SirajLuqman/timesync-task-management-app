package com.timesync;

public class UserStats {
    private int hoursLogged;
    private int tasksCompleted;
    private int productivityScore;

    // Empty constructor for Firebase
    public UserStats() {}

    // Constructor
    public UserStats(int hoursLogged, int tasksCompleted, int productivityScore) {
        this.hoursLogged = hoursLogged;
        this.tasksCompleted = tasksCompleted;
        this.productivityScore = productivityScore;
    }

    // Getters and setters
    public int getHoursLogged() {
        return hoursLogged;
    }

    public void setHoursLogged(int hoursLogged) {
        this.hoursLogged = hoursLogged;
    }

    public int getTasksCompleted() {
        return tasksCompleted;
    }

    public void setTasksCompleted(int tasksCompleted) {
        this.tasksCompleted = tasksCompleted;
    }

    public int getProductivityScore() {
        return productivityScore;
    }

    public void setProductivityScore(int productivityScore) {
        this.productivityScore = productivityScore;
    }
}