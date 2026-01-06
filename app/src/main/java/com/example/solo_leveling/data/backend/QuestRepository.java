package com.example.solo_leveling.data.backend;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.solo_leveling.data.models.PlayerStats;
import com.example.solo_leveling.data.models.Quest;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

public class QuestRepository {

    private static final String PREF = "quests_prefs_v1";
    private static final String KEY_QUESTS = "quests_json";
    private static final String KEY_TS = "quests_ts";
    private static final String KEY_LEVEL = "player_level";
    private static final String KEY_EXP = "player_exp";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public QuestRepository(Context ctx) {
        prefs = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    // ---------------- QUESTS ----------------
    public void saveQuests(List<Quest> quests) {
        prefs.edit()
                .putString(KEY_QUESTS, gson.toJson(quests))
                .putLong(KEY_TS, System.currentTimeMillis())
                .apply();
    }

    public List<Quest> loadQuests() {
        String json = prefs.getString(KEY_QUESTS, null);
        if (json == null) return new ArrayList<>();

        return gson.fromJson(json, new TypeToken<List<Quest>>() {}.getType());
    }

    public long getLastGeneratedTime() {
        return prefs.getLong(KEY_TS, 0);
    }

    // ---------------- PLAYER STATS ----------------
    public PlayerStats loadStats() {
        int level = prefs.getInt(KEY_LEVEL, 1);
        int exp = prefs.getInt(KEY_EXP, 0);
        return new PlayerStats(level, exp);
    }

    public void saveStats(PlayerStats stats) {
        prefs.edit()
                .putInt(KEY_LEVEL, stats.level)
                .putInt(KEY_EXP, stats.currentExp)
                .apply();
    }
}
