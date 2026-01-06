package com.example.solo_leveling.dashboard.fragments;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.solo_leveling.R;
import com.example.solo_leveling.ThemeColors;
import com.example.solo_leveling.ThemeManager;
import com.example.solo_leveling.ThemeUtils;
import com.example.solo_leveling.utils.LevelSystem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    // ================= FIREBASE =================
    private DatabaseReference userRef;
    private String uid;

    // ================= VIEWS =================
    private ImageView avatarView, editNameBtn;
    private TextView usernameText, levelText, xpText;
    private ProgressBar xpProgress;

    private Button btnApplyDefault, btnApplyKnight,
            btnApplyDragon, btnApplyAbsoluteOne;

    private Button btnUseXpBoost;

    // ================= DATA =================
    private final Map<String, Integer> avatarMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // 🎨 APPLY THEME BACKGROUND
        View root = view.findViewById(R.id.profileRoot);
        root.setBackground(ThemeUtils.createMainBackground());
        // 🎨 APPLY THEME COLORS (TEXT / BUTTONS)
        applyThemeColors(view);

        // ---------- Views ----------
        avatarView = view.findViewById(R.id.accountAvatar);
        editNameBtn = view.findViewById(R.id.btnEditName);
        usernameText = view.findViewById(R.id.accountName);
        levelText = view.findViewById(R.id.accountLevel);
        xpText = view.findViewById(R.id.accountXpText);
        xpProgress = view.findViewById(R.id.accountXpProgress);

        btnApplyDefault = view.findViewById(R.id.btnApplyDefault);
        btnApplyKnight = view.findViewById(R.id.btnApplyKnight);
        btnApplyDragon = view.findViewById(R.id.btnApplyDragon);
        btnApplyAbsoluteOne = view.findViewById(R.id.btnApplyAbsoluteOne);

        btnUseXpBoost = view.findViewById(R.id.btnUseXpBoost);

        ProgressBar xpProgress = view.findViewById(R.id.accountXpProgress);

        xpProgress.setProgressDrawable(
                ThemeUtils.createXpProgressDrawable()
        );

        TextView xpFraction = view.findViewById(R.id.accountXpText);
        xpFraction.setTextColor(ThemeColors.ACCENT);

        // ===============================
        // ---------- Firebase ----------
        // ===============================
        uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        userRef = FirebaseDatabase.getInstance()
                .getReference("players")
                .child(uid);

        // ---------- Init ----------
        initAvatarMap();
        setupClicks();

        observeProfile();
        observeStats();
        observeInventory();
        observeXpBoostState();
        applyGlassPanels(view);
        applyStoreTheme(view);
    }
    private void applyThemeColors(View view) {

        // Texts
        TextView name = view.findViewById(R.id.accountName);
        TextView level = view.findViewById(R.id.accountLevel);
        TextView xp = view.findViewById(R.id.accountXpText);

        if (name != null) name.setTextColor(ThemeColors.ACCENT);
        if (level != null) level.setTextColor(ThemeColors.ACCENT);
        if (xp != null) xp.setTextColor(ThemeColors.ACCENT);

        // Progress bar
        if (xpProgress != null) {
            xpProgress.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(ThemeColors.ACCENT)
            );
        }

        // Buttons
        tintButton(btnApplyDefault);
        tintButton(btnApplyKnight);
        tintButton(btnApplyDragon);
        tintButton(btnApplyAbsoluteOne);
        tintButton(btnUseXpBoost);
    }
    private void tintButton(Button button) {
        if (button == null) return;

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(ThemeColors.ACCENT_DARK)
        );
        button.setTextColor(android.graphics.Color.WHITE);
    }


    // ================= AVATARS =================
    private void initAvatarMap() {
        avatarMap.put("knight", R.drawable.avatar_knight);
        avatarMap.put("dragon", R.drawable.avatar_dragon);
        avatarMap.put("bear", R.drawable.avatar_bear);
    }
    private void applyGlassPanels(View root) {

        int[] glassIds = {
                R.id.themesContainer,
                R.id.consumablesContainer
        };

        for (int id : glassIds) {
            View v = root.findViewById(id);
            if (v != null) {
                v.setBackground(ThemeUtils.createGlassPanel());
            }
        }
    }


    // ================= PROFILE =================
    private void observeProfile() {

        userRef.child("profile")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snap) {

                        String name = snap.child("username").getValue(String.class);
                        String avatarId = snap.child("avatarId").getValue(String.class);

                        usernameText.setText(name == null ? "PLAYER" : name);

                        if (avatarId != null && avatarMap.containsKey(avatarId)) {
                            avatarView.setImageResource(avatarMap.get(avatarId));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    // ================= STATS =================
    private void observeStats() {

        userRef.child("stats")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snap) {

                        Long level = snap.child("level").getValue(Long.class);
                        Long currentExp = snap.child("currentExp").getValue(Long.class);
                        Long expToNext = snap.child("expToNext").getValue(Long.class);

                        if (level == null || currentExp == null || expToNext == null) return;

                        levelText.setText("LEVEL " + level);
                        xpText.setText(currentExp + " / " + expToNext + " XP");

                        xpProgress.setMax(expToNext.intValue());
                        xpProgress.setProgress(
                                Math.min(currentExp.intValue(), expToNext.intValue())
                        );
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    // ================= INVENTORY =================
    private void observeInventory() {

        userRef.child("inventory")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snap) {

                        Integer xpBoost =
                                snap.child("powerPotion").getValue(Integer.class);
                        Integer shield =
                                snap.child("streak_shield").getValue(Integer.class);

                        // 🔥 XP BOOST BUTTON
                        boolean hasXpBoost = xpBoost != null && xpBoost > 0;
                        btnUseXpBoost.setEnabled(hasXpBoost);
                        btnUseXpBoost.setAlpha(hasXpBoost ? 1f : 0.4f);

                        // 🔥 STREAK SHIELD BUTTON
                        boolean hasShield = shield != null && shield > 0;

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }


    // ================= XP BOOST STATE =================
    private void observeXpBoostState() {

        userRef.child("consumables")
                .child("powerPotion")
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        Boolean active = snapshot.child("active")
                                .getValue(Boolean.class);

                        if (active != null && active) {
                            btnUseXpBoost.setText("XP BOOST ACTIVE");
                            btnUseXpBoost.setEnabled(false);
                            btnUseXpBoost.setAlpha(0.6f);
                        } else {
                            btnUseXpBoost.setText("USE XP BOOST");
                            btnUseXpBoost.setAlpha(1f);
                            // 🔥 enabled/disabled inventory decide karega
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }


    // ================= UI ACTIONS =================
    private void setupClicks() {

        avatarView.setOnClickListener(v -> openAvatarPicker());
        editNameBtn.setOnClickListener(v -> openEditNameDialog());

        btnApplyDefault.setOnClickListener(v -> applyTheme("default"));
        btnApplyKnight.setOnClickListener(v -> applyTheme("knight"));
        btnApplyDragon.setOnClickListener(v -> applyTheme("dragon"));
        btnApplyAbsoluteOne.setOnClickListener(v -> applyTheme("absolute_one"));

        btnUseXpBoost.setOnClickListener(v -> useItem("powerPotion"));
    }

    // ================= USE ITEM =================
    private void useItem(String itemId) {

        DatabaseReference itemRef =
                userRef.child("inventory").child(itemId);

        itemRef.runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(
                    @NonNull MutableData data) {

                Integer val = data.getValue(Integer.class);
                if (val == null || val <= 0) {
                    return Transaction.abort();
                }

                data.setValue(val - 1);
                return Transaction.success(data);
            }

            @Override
            public void onComplete(
                    DatabaseError error,
                    boolean committed,
                    DataSnapshot snapshot) {

                if (!committed) return;

                if ("powerPotion".equals(itemId)) {

                    btnUseXpBoost.setEnabled(false);

                    LevelSystem.getInstance().activateXpBoost();

                    Toast.makeText(
                            requireContext(),
                            "XP Boost Activated for 24 hours!",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                if ("streak_shield".equals(itemId)) {
                    Toast.makeText(
                            requireContext(),
                            "Streak Shield Activated",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
    }

    // ================= HELPERS =================
    private void openAvatarPicker() {
        GridLayout grid = new GridLayout(requireContext());
        grid.setColumnCount(2);
        grid.setPadding(24, 24, 24, 24);

        for (String id : avatarMap.keySet()) {
            ImageView img = new ImageView(requireContext());
            img.setImageResource(avatarMap.get(id));
            img.setPadding(16, 16, 16, 16);
            img.setOnClickListener(v -> setAvatar(id));
            grid.addView(img);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Choose Avatar")
                .setView(grid)
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setAvatar(String avatarId) {
        userRef.child("profile").child("avatarId").setValue(avatarId);
    }

    private void openEditNameDialog() {
        EditText input = new EditText(requireContext());
        input.setText(usernameText.getText().toString());

        new AlertDialog.Builder(requireContext())
                .setTitle("Change Name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        userRef.child("profile")
                                .child("username")
                                .setValue(name);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyTheme(String themeId) {

        // 1️⃣ Save in Firebase (cloud sync / future use)
        userRef.child("profile")
                .child("activeTheme")
                .setValue(themeId);

        // 2️⃣ Apply theme locally + reload UI
        String resolvedTheme;

        switch (themeId) {
            case "knight":
                resolvedTheme = ThemeManager.KNIGHT;
                break;

            case "dragon":
                resolvedTheme = ThemeManager.DRAGON;
                break;

            case "absolute_one":
                resolvedTheme = ThemeManager.ABSOLUTE;
                break;

            default:
                resolvedTheme = ThemeManager.DEFAULT;
        }

        ThemeManager.applyAndReload(requireActivity(), resolvedTheme);

        Toast.makeText(
                requireContext(),
                "Theme Applied",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void applyStoreTheme(View root) {

        // =====================
        // HEADINGS
        // =====================
        TextView txtThemes = root.findViewById(R.id.txtThemes);
        TextView txtConsumables = root.findViewById(R.id.txtConsumables);

        if (txtThemes != null)
            txtThemes.setTextColor(ThemeColors.ACCENT);

        if (txtConsumables != null)
            txtConsumables.setTextColor(ThemeColors.ACCENT);


        // =====================
        // ALL BUTTONS (AUTO)
        // =====================
        if (root instanceof ViewGroup) {
            applyButtonThemeRecursively((ViewGroup) root);
        }
    }
    private void applyButtonThemeRecursively(ViewGroup parent) {

        for (int i = 0; i < parent.getChildCount(); i++) {

            View child = parent.getChildAt(i);

            if (child instanceof Button) {

                Button btn = (Button) child;

                btn.setBackgroundTintList(
                        ColorStateList.valueOf(ThemeColors.ACCENT)
                );

                btn.setTextColor(Color.BLACK);
            }

            else if (child instanceof ViewGroup) {
                applyButtonThemeRecursively((ViewGroup) child);
            }
        }
    }


}
