package com.example.solo_leveling.data.models;

public class Quest {
    public String title;
    public String description;
    public String difficulty;  // EASY, MEDIUM, HARD
    public int expReward;
    public boolean isCompleted;

    public Quest() {}

    public Quest(String title, String description, String difficulty, int expReward) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.expReward = expReward;
        this.isCompleted = false;
    }
}
