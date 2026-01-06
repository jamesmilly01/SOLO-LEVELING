package com.example.solo_leveling;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class ThemeManager {

    private static final String PREFS = "theme_prefs";
    private static final String KEY_THEME = "current_theme";

    // ===== THEME IDS =====
    public static final String DEFAULT = "default";
    public static final String KNIGHT = "knight";
    public static final String DRAGON = "dragon";
    public static final String ABSOLUTE = "absolute";

    // ================================
    // APPLY THEME (CORE METHOD)
    // ================================
    public static void applyTheme(Context context, String themeId) {

        switch (themeId) {

            // 🛡️ KNIGHT
            case KNIGHT:
                ThemeColors.ACCENT = Color.parseColor("#B0BEC5");
                ThemeColors.ACCENT_DARK = Color.parseColor("#78909C");
                ThemeColors.CARD_BG = Color.parseColor("#0D1B24");

                ThemeColors.BG_START = Color.parseColor("#0B141A");
                ThemeColors.BG_CENTER = Color.parseColor("#1C2A35");
                ThemeColors.BG_END = Color.BLACK;
                break;

            // 🐉 DRAGON MONARCH
            case DRAGON:
                ThemeColors.ACCENT = Color.parseColor("#FF3D00");
                ThemeColors.ACCENT_DARK = Color.parseColor("#BF360C");
                ThemeColors.CARD_BG = Color.parseColor("#140000");

                ThemeColors.BG_START = Color.parseColor("#160000");
                ThemeColors.BG_CENTER = Color.parseColor("#2A0000");
                ThemeColors.BG_END = Color.BLACK;
                break;

            // 👁️ ABSOLUTE ONE
            case ABSOLUTE:
                ThemeColors.ACCENT = Color.parseColor("#9C27B0");
                ThemeColors.ACCENT_DARK = Color.parseColor("#6A1B9A");
                ThemeColors.CARD_BG = Color.parseColor("#05000A");

                ThemeColors.BG_START = Color.parseColor("#100014");
                ThemeColors.BG_CENTER = Color.parseColor("#24002E");
                ThemeColors.BG_END = Color.BLACK;
                break;

            // ⚔️ SOLO LEVELING DEFAULT
            default:
                ThemeColors.ACCENT = Color.parseColor("#00FFFF");
                ThemeColors.ACCENT_DARK = Color.parseColor("#0099AA");
                ThemeColors.CARD_BG = Color.parseColor("#0A0F1F");

                ThemeColors.BG_START = Color.parseColor("#021018");
                ThemeColors.BG_CENTER = Color.parseColor("#061429");
                ThemeColors.BG_END = Color.BLACK;
                break;
        }

        saveTheme(context, themeId);
    }

    // ================================
    // LOAD SAVED THEME (CALL ON APP START)
    // ================================
    public static void applySavedTheme(Context context) {
        applyTheme(context, getSavedTheme(context));
    }

    // ================================
    // SAVE / LOAD
    // ================================
    private static void saveTheme(Context context, String themeId) {
        SharedPreferences sp =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_THEME, themeId).apply();
    }

    public static String getSavedTheme(Context context) {
        SharedPreferences sp =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_THEME, DEFAULT);
    }

    // ================================
    // APPLY + RELOAD SCREEN
    // ================================
    public static void applyAndReload(Activity activity, String themeId) {
        applyTheme(activity, themeId);
        activity.recreate();
    }
}
