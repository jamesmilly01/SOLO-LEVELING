package com.example.solo_leveling.dashboard.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.solo_leveling.Ads.RewardedAdManager;
import com.example.solo_leveling.R;
import com.example.solo_leveling.ThemeUtils;
import com.example.solo_leveling.data.backend.PlayerRepository;
import com.example.solo_leveling.utils.LevelSystem;
import com.google.firebase.database.*;
import com.example.solo_leveling.ThemeColors;
import android.graphics.Color;

public class StoreFragment extends Fragment {

    private TextView tvPlayerName, tvShards;
    private PlayerRepository repo;
    private int currentShards = 0;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_store, container, false);

        View storeRoot = v.findViewById(R.id.storeRoot);
        storeRoot.setBackground(ThemeUtils.createMainBackground());


        tvPlayerName = v.findViewById(R.id.tvPlayerName);
        tvShards = v.findViewById(R.id.tvShards);

        repo = PlayerRepository.getInstance();
        repo.createPlayerIfMissing();

        observePlayerData();

        // 🔹 ADS
        View cardWatchAds = v.findViewById(R.id.cardWatchAds);

        RewardedAdManager adManager =
                new RewardedAdManager(
                        requireContext(),
                        RewardedAdManager.Mode.LIMITED
                );

        cardWatchAds.setOnClickListener(view -> {

            adManager.showAd(requireActivity(), () -> {

                PlayerRepository.getInstance().rewardAd(); // +1 shard

                Toast.makeText(
                        requireContext(),
                        "+1 shard rewarded",
                        Toast.LENGTH_SHORT
                ).show();
            });
        });



        // 🔹 SHARD PACKS
        v.findViewById(R.id.card25Shards)
                .setOnClickListener(view -> buyShardPack(25));

        v.findViewById(R.id.card50Shards)
                .setOnClickListener(view -> buyShardPack(50));

        v.findViewById(R.id.card500Shards)
                .setOnClickListener(view -> buyShardPack(500));

        // 🔹 CONSUMABLES
        v.findViewById(R.id.cardStreakShield)
                .setOnClickListener(view -> buyConsumable("streakShield", 50));

        v.findViewById(R.id.cardPowerPotion)
                .setOnClickListener(view -> buyConsumable("powerPotion", 30));

        // 🔹 COSMETICS
        v.findViewById(R.id.cardAntKing)
                .setOnClickListener(view -> buyCosmetic("antKing", 1000));

        v.findViewById(R.id.cardKnight)
                .setOnClickListener(view -> buyCosmetic("knight", 500));

        v.findViewById(R.id.cardDragon)
                .setOnClickListener(view -> buyCosmetic("dragonMonarch", 2500));

        v.findViewById(R.id.cardAbsolute)
                .setOnClickListener(view -> buyCosmetic("absoluteOne", 5000));

        applyTheme(v);

        return v;
    }

    // ================= OBSERVE =================

    private void observePlayerData() {

        repo.observePlayerName(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                if (s.exists()) tvPlayerName.setText(s.getValue(String.class));
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });

        repo.observeShards(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot s) {
                if (s.exists()) {
                    currentShards = s.getValue(Integer.class);
                    tvShards.setText(String.valueOf(currentShards));
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    // ================= BUY =================

    private void buyConsumable(String id, int price) {

        if (currentShards < price) {
            toast("Not enough shards");
            return;
        }

        repo.spendShards(price);

        // 🔥 ONLY ADD TO INVENTORY
        repo.addItem(id);

        toast("Purchased & added to inventory");
    }



    private void buyCosmetic(String id, int price) {
        if (currentShards < price) {
            toast("Not enough shards");
            return;
        }
        repo.spendShards(price);
        repo.buyCosmetic(id);
        toast("Cosmetic unlocked!");
    }
    private void applyTheme(View v) {

        // 🔮 Top bar glass
        v.findViewById(R.id.topBar)
                .setBackground(ThemeUtils.createGlassPanel());

        // 🔮 Player name
        tvPlayerName.setTextColor(Color.WHITE);

        // 🔮 Shards count (accent)
        tvShards.setTextColor(ThemeColors.ACCENT);

        // 🔮 Section titles
        int accent = ThemeColors.ACCENT;

        ((TextView) v.findViewById(R.id.titleShards))
                .setTextColor(accent);

        ((TextView) v.findViewById(R.id.titleConsumables))
                .setTextColor(accent);

        ((TextView) v.findViewById(R.id.titleCosmetics))
                .setTextColor(accent);

        // 🔮 All store cards (glass)
        int[] cardIds = {
                R.id.cardWatchAds,
                R.id.card25Shards,
                R.id.card50Shards,
                R.id.card500Shards,
                R.id.cardStreakShield,
                R.id.cardPowerPotion,
                R.id.cardAntKing,
                R.id.cardKnight,
                R.id.cardDragon,
                R.id.cardAbsolute
        };

        for (int id : cardIds) {
            View card = v.findViewById(id);
            if (card != null) {
                card.setBackground(ThemeUtils.createGlassPanel());
            }
        }
    }


    private void buyShardPack(int amount) {
        repo.buyShardPack(amount);
        toast("+" + amount + " shards added");
    }

    private void toast(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
