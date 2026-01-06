package com.example.solo_leveling.utils;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.solo_leveling.data.backend.PlayerRepository;
import com.example.solo_leveling.data.models.PlayerStats;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

/**
 * Callback for async XP boost check
 */
interface XpBoostCallback {
    void onResult(boolean isActive);
}

public class LevelSystem {

    // ================= SINGLETON =================
    private static LevelSystem instance;

    private final PlayerRepository repo;
    private PlayerStats cachedStats;   // 🔥 local cache (UI ke liye)

    // ================= CONSTRUCTOR =================
    private LevelSystem() {
        repo = PlayerRepository.getInstance();

        // 🔥 Observe Firebase & keep cache updated
        repo.observePlayerStats(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                PlayerStats stats = snapshot.getValue(PlayerStats.class);
                if (stats != null) {
                    cachedStats = stats;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    // ================= GET INSTANCE =================
    public static LevelSystem getInstance() {
        if (instance == null) {
            instance = new LevelSystem();
        }
        return instance;
    }

    // ================= SAFE GETTERS =================
    public int getLevel() {
        return cachedStats != null ? cachedStats.level : 1;
    }

    public int getCurrentXP() {
        return cachedStats != null ? cachedStats.currentExp : 0;
    }

    public int getNextXp() {
        return cachedStats != null ? cachedStats.expToNext : 500;
    }

    public int getSTR() {
        return cachedStats != null ? cachedStats.STR : 10;
    }

    public int getINT() {
        return cachedStats != null ? cachedStats.INT : 10;
    }

    public int getAGI() {
        return cachedStats != null ? cachedStats.AGI : 10;
    }

    public int getSTA() {
        return cachedStats != null ? cachedStats.STA : 10;
    }

    // ================= XP BOOST =================

    /**
     * Activate or extend XP Boost (24h)
     */
    public void activateXpBoost() {

        DatabaseReference boostRef =
                repo.getPlayerRef()
                        .child("consumables")
                        .child("powerPotion");

        boostRef.runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData data) {

                long now = System.currentTimeMillis();
                long duration = 24L * 60 * 60 * 1000;

                Map<String, Object> current =
                        (Map<String, Object>) data.getValue();

                if (current != null) {

                    Boolean active = (Boolean) current.get("active");
                    Long expiresAt = (Long) current.get("expiresAt");

                    if (Boolean.TRUE.equals(active)
                            && expiresAt != null
                            && now < expiresAt) {

                        // 🔥 extend boost
                        current.put("expiresAt", expiresAt + duration);
                        data.setValue(current);
                        return Transaction.success(data);
                    }
                }

                // 🔥 create new boost
                Map<String, Object> newBoost = new HashMap<>();
                newBoost.put("active", true);
                newBoost.put("expiresAt", now + duration);

                data.setValue(newBoost);
                return Transaction.success(data);
            }

            @Override
            public void onComplete(
                    DatabaseError error,
                    boolean committed,
                    DataSnapshot snapshot) {

                if (error != null) {
                    Log.e("XPBOOST", "Activation failed", error.toException());
                } else {
                    Log.d("XPBOOST", "XP Boost activated");
                }
            }
        });
    }

    /**
     * Check if XP Boost is active
     */
    public void checkXpBoost(XpBoostCallback callback) {

        repo.getPlayerRef()
                .child("consumables")
                .child("powerPotion")
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        Boolean active = snapshot.child("active")
                                .getValue(Boolean.class);

                        Long expiresAt = snapshot.child("expiresAt")
                                .getValue(Long.class);

                        long now = System.currentTimeMillis();

                        if (active != null && active &&
                                expiresAt != null && now < expiresAt) {

                            callback.onResult(true);

                        } else {
                            // 🔥 auto-disable expired boost
                            snapshot.getRef()
                                    .child("active")
                                    .setValue(false);

                            callback.onResult(false);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onResult(false);
                    }
                });
    }


    // ================= XP SYSTEM =================

    /**
     * 🔥 Add XP using Firebase Transaction
     * XP Boost is applied automatically
     */
    public void addXP(int baseAmount) {

        if (baseAmount <= 0) return;

        checkXpBoost(isBoostActive -> {

            int finalAmount = isBoostActive
                    ? baseAmount * 2
                    : baseAmount;

            repo.getPlayerRef()
                    .child("stats")
                    .runTransaction(new Transaction.Handler() {

                        @NonNull
                        @Override
                        public Transaction.Result doTransaction(
                                @NonNull MutableData currentData) {

                            PlayerStats stats =
                                    currentData.getValue(PlayerStats.class);

                            if (stats == null) {
                                stats = new PlayerStats(1, 0);
                            }

                            stats.addExp(finalAmount);
                            currentData.setValue(stats);

                            return Transaction.success(currentData);
                        }

                        @Override
                        public void onComplete(
                                DatabaseError error,
                                boolean committed,
                                DataSnapshot snapshot) {
                        }
                    });
        });
    }
}
