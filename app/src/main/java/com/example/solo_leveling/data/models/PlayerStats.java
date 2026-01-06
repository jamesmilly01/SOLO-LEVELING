package com.example.solo_leveling.data.models;

public class PlayerStats {

    // 🔹 CORE PROGRESSION
    public int level;
    public int currentExp;
    public int expToNext;

    // 🔹 CORE STATS
    public int STR;
    public int INT;
    public int AGI;
    public int STA;

    // 🔹 REQUIRED EMPTY CONSTRUCTOR (Firebase)
    public PlayerStats() {
        // Firebase needs this
    }

    // 🔹 FIRST-TIME PLAYER / MANUAL CREATE
    public PlayerStats(int level, int currentExp) {
        this.level = Math.max(1, level);
        this.currentExp = Math.max(0, currentExp);

        // base stats
        this.STR = 10;
        this.INT = 10;
        this.AGI = 10;
        this.STA = 10;

        recalcExpNeeded();
    }

    // 🔹 XP REQUIRED FOR NEXT LEVEL
    public void recalcExpNeeded() {
        this.expToNext = 500 * level;
    }

    /**
     * 🔥 Adds XP and handles multi-level-ups
     * @return true if at least one level-up happened
     */
    public boolean addExp(int amount) {
        if (amount <= 0) return false;

        currentExp += amount;
        boolean leveledUp = false;

        while (currentExp >= expToNext) {
            currentExp -= expToNext;
            level++;
            leveledUp = true;

            // LEVEL-UP REWARDS
            STR += 2;
            INT += 2;
            AGI += 2;
            STA += 3;

            recalcExpNeeded();
        }

        return leveledUp;
    }

}
