package com.example.solo_leveling.data.backend;

import androidx.annotation.NonNull;

import com.example.solo_leveling.data.models.PlayerStats;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class PlayerRepository {

    private static PlayerRepository instance;
    private final DatabaseReference playerRef;

    private PlayerRepository() {

        String uid = FirebaseAuth.getInstance().getUid();

        if (uid == null) {
            throw new IllegalStateException("User not logged in");
        }

        playerRef = FirebaseDatabase.getInstance()
                .getReference("players")
                .child(uid);
    }

    public static PlayerRepository getInstance() {
        if (instance == null) {
            instance = new PlayerRepository();
        }
        return instance;
    }
    public void getStreakShieldCount(ValueEventListener listener) {
        getPlayerRef()
                .child("inventory")
                .child("streakShield")
                .addListenerForSingleValueEvent(listener);
    }
    public void consumeStreakShield(int count) {

        DatabaseReference ref = getPlayerRef()
                .child("inventory")
                .child("streakShield");

        ref.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData data) {

                Integer current = data.getValue(Integer.class);
                if (current == null || current < count) {
                    return Transaction.success(data);
                }

                data.setValue(current - count);
                return Transaction.success(data);
            }

            @Override
            public void onComplete(
                    DatabaseError error,
                    boolean committed,
                    DataSnapshot snapshot) {
            }
        });
    }


    // ================= PLAYER INIT =================

    public void createPlayerIfMissing() {
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) return;

                PlayerStats stats = new PlayerStats(1, 0);

                playerRef.child("stats").setValue(stats);
                playerRef.child("economy").child("shards").setValue(0);
                playerRef.child("profile").child("name").setValue("PLAYER");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    // ================= STATS =================

    public void observePlayerStats(ValueEventListener listener) {
        playerRef.child("stats").addValueEventListener(listener);
    }

    public void savePlayerStats(PlayerStats stats) {
        playerRef.child("stats").setValue(stats);
    }

    // ================= XP SYSTEM (SAFE) =================

    public void addXp(int amount) {
        playerRef.child("stats").runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {

                PlayerStats stats = currentData.getValue(PlayerStats.class);

                if (stats == null) {
                    stats = new PlayerStats(1, 0);
                }

                // 🔥 XP + LEVEL LOGIC DIRECTLY
                stats.addExp(amount);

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
    }

    // ================= SHARDS =================

    public void observeShards(ValueEventListener listener) {
        playerRef.child("economy").child("shards")
                .addValueEventListener(listener);
    }

    public void addShards(int amount) {
        playerRef.child("economy").child("shards")
                .setValue(ServerValue.increment(amount));
    }

    public void spendShards(int amount) {
        playerRef.child("economy").child("shards")
                .setValue(ServerValue.increment(-amount));
    }

    // ================= INVENTORY =================

    public void addItem(String itemId) {
        playerRef.child("inventory")
                .child(itemId)
                .setValue(ServerValue.increment(1));
    }

    public void observeItem(String itemId, ValueEventListener listener) {
        playerRef.child("inventory")
                .child(itemId)
                .addValueEventListener(listener);
    }

    // ================= PROFILE =================

    public void observePlayerName(ValueEventListener listener) {
        playerRef.child("profile").child("name")
                .addValueEventListener(listener);
    }

    // ================= EXTRAS =================

    public void rewardAd() {
        addShards(1);
    }

    public void buyShardPack(int amount) {
        addShards(amount);
    }

    public void buyCosmetic(String itemId) {
        playerRef.child("inventory")
                .child(itemId)
                .setValue(true);
    }

    public DatabaseReference getPlayerRef() {
        return playerRef;
    }
}
