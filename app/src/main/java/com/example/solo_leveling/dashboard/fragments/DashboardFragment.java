package com.example.solo_leveling.dashboard.fragments;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.solo_leveling.R;
import com.example.solo_leveling.utils.LevelSystem;
import com.example.solo_leveling.data.backend.PlayerRepository;
import com.example.solo_leveling.data.models.PlayerStats;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.example.solo_leveling.Ads.RewardedAdManager;

import com.example.solo_leveling.ThemeColors;
import com.example.solo_leveling.ThemeUtils;
import com.example.solo_leveling.ThemeManager;
import android.graphics.drawable.Drawable;



import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class DashboardFragment extends Fragment {


    private static final String PREFS_NAME = "quests_prefs";
    private static final int PERSONAL_FREE_SLOTS = 3;

    private TextView playerLevel, xpFraction, playerStreak;
    private ProgressBar xpProgress;
    private TextView statStr, statInt, statAgi, statSta;
    private LinearLayout questsContainer;
    private TextView tabDaily, tabPersonal;
    private RewardedAdManager adManager;


    private PlayerRepository repo;
    private LevelSystem levelSystem;
    private SharedPreferences prefs;
    private DatabaseReference userRef;
    private String uid;
    private ImageView dashboardAvatar;

    private final Map<String, Integer> avatarMap = new HashMap<>();

    private boolean showingDaily = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        dashboardAvatar = view.findViewById(R.id.playerAvatar);

        uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        userRef = FirebaseDatabase.getInstance()
                .getReference("players")
                .child(uid);

        initAvatarMap();
        observeProfileAvatar();
        ThemeManager.applySavedTheme(requireContext());
        View scrollRoot = view.findViewById(R.id.scrollRoot);
        scrollRoot.setBackground(ThemeUtils.createMainBackground());


        // ✅ Views
        playerLevel = view.findViewById(R.id.playerLevel);
        xpFraction = view.findViewById(R.id.xpFraction);
        xpProgress = view.findViewById(R.id.xpProgress);
        statStr = view.findViewById(R.id.statStr);
        statInt = view.findViewById(R.id.statInt);
        statAgi = view.findViewById(R.id.statAgi);
        statSta = view.findViewById(R.id.statSta);
        questsContainer = view.findViewById(R.id.questsContainer);
        playerStreak = view.findViewById(R.id.playerStreak);
        playerLevel.setTextColor(Color.WHITE);
        xpFraction.setTextColor(ThemeColors.ACCENT);
        playerStreak.setTextColor(Color.parseColor("#FFD700")); // streak gold stays fixed

        View xpContainer = view.findViewById(R.id.xpContainer);
        View statsContainer = view.findViewById(R.id.statsContainer);
        View tabsContainer = view.findViewById(R.id.tabsContainer);

        xpContainer.setBackground(ThemeUtils.createGlassPanel());
        statsContainer.setBackground(ThemeUtils.createGlassPanel());
        view.findViewById(R.id.playerSection)
                .setBackground(ThemeUtils.createGlassPanel());
        tabsContainer.setBackground(ThemeUtils.createGlassPanel());

        uid = FirebaseAuth.getInstance().getUid();
        userRef = FirebaseDatabase.getInstance()
                .getReference("players")
                .child(uid);

        initAvatarMap();
        observeProfileAvatar();

// Player avatar
        ImageView avatar = view.findViewById(R.id.playerAvatar);
        avatar.setBackground(ThemeUtils.createGlassPanel());
        avatar.setClipToOutline(true);
        statStr.setTextColor(Color.WHITE);
        statInt.setTextColor(Color.WHITE);
        statAgi.setTextColor(Color.WHITE);
        statSta.setTextColor(Color.WHITE);

        tabDaily = view.findViewById(R.id.tabDailyQuests);
        tabPersonal = view.findViewById(R.id.tabPersonalQuests);
        adManager = new RewardedAdManager(
                requireContext(),
                RewardedAdManager.Mode.UNLIMITED
        );



        // ✅ Systems
        repo = PlayerRepository.getInstance();
        levelSystem = LevelSystem.getInstance();
        prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        repo.createPlayerIfMissing();

        repo.observePlayerStats(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                PlayerStats stats = snapshot.getValue(PlayerStats.class);
                if (stats == null) return;

                playerLevel.setText("LEVEL " + stats.level);
                xpFraction.setText(stats.currentExp + " / " + stats.expToNext);
                xpProgress.setMax(stats.expToNext);
                xpProgress.setProgress(stats.currentExp);

                Drawable progressDrawable = xpProgress.getProgressDrawable().mutate();
                progressDrawable.setTint(ThemeColors.ACCENT);
                xpProgress.setProgressDrawable(progressDrawable);

                statStr.setText("STR: " + stats.STR);
                statInt.setText("INT: " + stats.INT);
                statAgi.setText("AGI: " + stats.AGI);
                statSta.setText("STA: " + stats.STA);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // ✅ Tabs
        tabDaily.setOnClickListener(v -> switchTab(true));
        tabPersonal.setOnClickListener(v -> switchTab(false));

        checkAndResetAt4AM();
        loadAllDailyQuests();
        updateStreakText();
    }
    private void initAvatarMap() {
        avatarMap.put("knight", R.drawable.avatar_knight);
        avatarMap.put("dragon", R.drawable.avatar_dragon);
        avatarMap.put("bear", R.drawable.avatar_bear);
    }
    private void observeProfileAvatar() {

        userRef.child("profile")
                .child("avatarId")
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        String avatarId = snapshot.getValue(String.class);

                        if (avatarId != null && avatarMap.containsKey(avatarId)) {
                            dashboardAvatar.setImageResource(
                                    avatarMap.get(avatarId)
                            );
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }


    private void switchTab(boolean daily) {
        showingDaily = daily;

        if (daily) {
            tabDaily.setBackgroundResource(R.drawable.tab_active);
            tabDaily.getBackground().mutate()
                    .setTint(ThemeColors.ACCENT);
            tabDaily.setTextColor(Color.BLACK);

            tabPersonal.setBackgroundResource(R.drawable.tab_inactive);
            tabPersonal.getBackground().mutate()
                    .setTint(ThemeColors.CARD_BG);
            tabPersonal.setTextColor(0xFFAAAAAA);

            loadAllDailyQuests();

        } else {
            tabDaily.setBackgroundResource(R.drawable.tab_inactive);
            tabDaily.getBackground().mutate()
                    .setTint(ThemeColors.CARD_BG);
            tabDaily.setTextColor(0xFFAAAAAA);

            tabPersonal.setBackgroundResource(R.drawable.tab_active);
            tabPersonal.getBackground().mutate()
                    .setTint(ThemeColors.ACCENT);
            tabPersonal.setTextColor(Color.BLACK);

            loadPersonalQuests();
        }
    }


    // ================= PERSONAL QUESTS =================
    // ================= PERSONAL QUESTS =================
    private void loadPersonalQuests() {

        questsContainer.removeAllViews();

        int unlockedExtras = prefs.getInt("personal_unlocked_slots_count", 0);
        int totalSlots = PERSONAL_FREE_SLOTS + unlockedExtras;

        // ================= TASK SLOTS =================
        for (int i = 0; i < totalSlots; i++) {

            View card = LayoutInflater.from(requireContext())
                    .inflate(R.layout.quests_item, questsContainer, false);
            applyQuestTheme(card);


            TextView title = card.findViewById(R.id.questTitle);
            TextView subtitle = card.findViewById(R.id.questDesc);
            TextView extra = card.findViewById(R.id.questExtra);
            Button btn = card.findViewById(R.id.btnComplete);

            LinearLayout root = (LinearLayout) card;

            String textKey = "personal_slot_text_" + i;
            String doneKey = "personal_slot_done_" + i;

            title.setText("Personal Task " + (i + 1));
            subtitle.setVisibility(View.GONE);
            extra.setVisibility(View.GONE);

            EditText taskInput = new EditText(requireContext());
            taskInput.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            taskInput.setHint("Enter your task");
            taskInput.setText(prefs.getString(textKey, ""));
            taskInput.setTextColor(Color.WHITE);
            taskInput.setHintTextColor(Color.parseColor("#55FFFFFF"));

            // insert below title
            root.addView(taskInput, 1);

            boolean isDone = prefs.getBoolean(doneKey, false);

            if (isDone) {
                btn.setText("Done");
                btn.setEnabled(false);
                taskInput.setEnabled(false);
            } else {
                btn.setText("Complete");
            }

            taskInput.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    prefs.edit()
                            .putString(textKey, taskInput.getText().toString())
                            .apply();
                }
            });

            btn.setOnClickListener(v -> {

                if (taskInput.getText().toString().trim().isEmpty()) {
                    Toast.makeText(
                            requireContext(),
                            "Enter a task first",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                prefs.edit()
                        .putBoolean(doneKey, true)
                        .apply();

                btn.setText("Done");
                btn.setEnabled(false);
                taskInput.setEnabled(false);
            });

            questsContainer.addView(card);
        }

        // ================= WATCH AD SLOT =================
        View adCard = LayoutInflater.from(requireContext())
                .inflate(R.layout.quests_item, questsContainer, false);

        TextView title = adCard.findViewById(R.id.questTitle);
        TextView subtitle = adCard.findViewById(R.id.questDesc);
        TextView extra = adCard.findViewById(R.id.questExtra);
        Button btn = adCard.findViewById(R.id.btnComplete);

        title.setText("Unlock New Slot");
        subtitle.setText("Watch Ad to add one more task slot");
        extra.setVisibility(View.GONE);

        btn.setText("Watch Ad");

        // 🔥 AD PLAYS ONLY ON CLICK (no auto play)
        Activity activity = getActivity();
        if (activity == null) {
            Toast.makeText(requireContext(),
                    "Please try again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btn.setOnClickListener(v -> {
            if (activity == null) {
                Toast.makeText(requireContext(),
                        "Please try again",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            adManager.showAd(activity, () -> {

                int newCount =
                        prefs.getInt("personal_unlocked_slots_count", 0) + 1;

                prefs.edit()
                        .putInt("personal_unlocked_slots_count", newCount)
                        .apply();

                loadPersonalQuests();
            });
        });



        questsContainer.addView(adCard);
    }
    private void handleStreakUpdateWithShield() {

        String today = today();
        String lastDate = prefs.getString("last_streak_date", "");

        if (lastDate.isEmpty()) {
            // first time user
            prefs.edit()
                    .putInt("streak_count", 1)
                    .putString("last_streak_date", today)
                    .apply();
            updateStreakText();
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date last = sdf.parse(lastDate);
            Date now = sdf.parse(today);

            long diffMillis = now.getTime() - last.getTime();
            int missedDays = (int) (diffMillis / (1000 * 60 * 60 * 24)) - 1;

            if (missedDays <= 0) {
                // normal increment
                incrementLocalStreak(today);
                return;
            }

            // 🔥 MISSED DAYS → CHECK STREAK SHIELD
            repo.getStreakShieldCount(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    Integer shield = snapshot.getValue(Integer.class);
                    if (shield == null) shield = 0;

                    if (shield >= missedDays) {
                        // 🛡️ shield saves streak
                        repo.consumeStreakShield(missedDays);
                        incrementLocalStreak(today);
                    } else {
                        // ❌ streak broken
                        resetLocalStreak(today);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void incrementLocalStreak(String today) {
        int streak = prefs.getInt("streak_count", 0) + 1;
        prefs.edit()
                .putInt("streak_count", streak)
                .putString("last_streak_date", today)
                .apply();
        updateStreakText();
    }

    private void resetLocalStreak(String today) {
        prefs.edit()
                .putInt("streak_count", 1)
                .putString("last_streak_date", today)
                .apply();
        updateStreakText();
    }







    // ================= DATE & STREAK =================
    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private void tryIncreaseStreakInstantly() {
        String today = today();
        String last = prefs.getString("last_streak_date", "");
        if (today.equals(last)) return;

        int streak = prefs.getInt("streak_count", 0) + 1;
        prefs.edit()
                .putInt("streak_count", streak)
                .putString("last_streak_date", today)
                .apply();

        updateStreakText();
    }

    private void updateStreakText() {
        int streak = prefs.getInt("streak_count", 0);
        playerStreak.setText(streak + "-Day Streak");
    }

    // ================= DAILY QUESTS LOADING =================
    private void loadAllDailyQuests() {
        questsContainer.removeAllViews();
        try {
            loadEssentialsQuests();
            loadBasicDailyQuests();
            loadLevelPatternQuests();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadEssentialsQuests() { loadQuestFile(R.raw.essentials, "Daily Essentials"); }
    private void loadBasicDailyQuests() {
        addSectionTitle("Daily Fitness");
        addQuestCard("Running", "Distance", "2 km", "run");
        addQuestCard("Meditation", "Focus", "10 min", "meditate");
    }
    private void loadLevelPatternQuests() {
        loadQuestFile(R.raw.height_plan, "Height Plan");
        loadQuestFile(R.raw.strength_plan, "Strength Plan");
        loadQuestFile(R.raw.discipline_plan, "Discipline Plan");
    }

    private void loadQuestFile(int rawId, String title) {
        try {
            String jsonStr = readRawResourceFile(rawId);
            JSONObject json = new JSONObject(jsonStr);
            JSONArray arr = json.getJSONArray("activities");
            addSectionTitle(title);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                addQuestCard(
                        o.getString("name"),
                        o.getString("type"),
                        o.optString("description", ""),
                        o.getString("id")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void applyQuestTheme(View card) {

        LinearLayout root = card.findViewById(R.id.questRoot);
        TextView title = card.findViewById(R.id.questTitle);
        TextView desc = card.findViewById(R.id.questDesc);
        TextView extra = card.findViewById(R.id.questExtra);
        Button btn = card.findViewById(R.id.btnComplete);

        // 🟣 Card background

        // 🟣 Text colors
        title.setTextColor(Color.WHITE);
        desc.setTextColor(ThemeUtils.adjustAlpha(Color.WHITE, 0.75f));
        extra.setTextColor(ThemeUtils.adjustAlpha(Color.WHITE, 0.55f));

        // 🟣 Button style
        btn.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(ThemeColors.ACCENT)
        );
        btn.setTextColor(Color.BLACK);
        root.setBackground(ThemeUtils.createGlassPanel());
        root.setElevation(6f);
    }


    private void addSectionTitle(String title) {
        TextView tv = new TextView(requireContext());
        tv.setText(title);
        tv.setTextSize(18);
        tv.setPadding(16, 24, 16, 8);
        tv.setTextColor(ThemeColors.ACCENT);
        questsContainer.addView(tv);
    }

    private void addQuestCard(String name, String type, String display, String id) {
        View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.quests_item, questsContainer, false);
        applyQuestTheme(card);




        TextView title = card.findViewById(R.id.questTitle);
        TextView subtitle = card.findViewById(R.id.questDesc);
        Button btn = card.findViewById(R.id.btnComplete);
        card.setBackgroundColor(ThemeColors.CARD_BG);

        title.setTextColor(Color.WHITE);
        subtitle.setTextColor(ThemeUtils.adjustAlpha(Color.WHITE, 0.7f));

        btn.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(ThemeColors.ACCENT)
        );
        btn.setTextColor(Color.BLACK);


        title.setText(name);
        subtitle.setText(type + " • " + display);

        String key = "quest_" + id;
        boolean done = prefs.getBoolean(key, false);
        if (done) { btn.setText("Done"); btn.setEnabled(false); }

        btn.setOnClickListener(v -> {
            if (prefs.getBoolean(key, false)) return;
            prefs.edit().putBoolean(key, true).apply();
            levelSystem.addXP(50);
            btn.setText("Done");
            btn.setEnabled(false);
            handleStreakUpdateWithShield();

        });

        questsContainer.addView(card);
    }

    private void checkAndResetAt4AM() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 4);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        long today4AM = cal.getTimeInMillis();
        long now = System.currentTimeMillis();
        if (now < today4AM) return;

        long lastReset = prefs.getLong("last_reset_day", -1);
        if (lastReset == today4AM) return;

        resetAllQuestFlags();
        prefs.edit().putLong("last_reset_day", today4AM).apply();
    }

    private void resetAllQuestFlags() {

        SharedPreferences.Editor editor = prefs.edit();

        for (String key : prefs.getAll().keySet()) {

            // DAILY QUESTS
            if (key.startsWith("quest_")) {
                editor.remove(key);
            }

            // PERSONAL QUESTS (TEXT + DONE)
            if (key.startsWith("personal_slot_text_")
                    || key.startsWith("personal_slot_done_")) {
                editor.remove(key);
            }
        }

        editor.apply();
    }


    private String readRawResourceFile(int rawId) {
        try {
            InputStream is = getResources().openRawResource(rawId);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
