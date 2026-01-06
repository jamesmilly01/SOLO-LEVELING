package com.example.solo_leveling;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;

public class ThemeUtils {

    // ===============================
    // MAIN APP BACKGROUND (GRADIENT)
    // ===============================
    public static Drawable createMainBackground() {

        // 🔹 Vertical gradient
        GradientDrawable mainGradient = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        ThemeColors.BG_START,
                        ThemeColors.BG_CENTER,
                        ThemeColors.BG_END
                }
        );
        mainGradient.setShape(GradientDrawable.RECTANGLE);

        // 🔹 Subtle radial glow (top-center)
        GradientDrawable glow = new GradientDrawable();
        glow.setShape(GradientDrawable.OVAL);
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setGradientRadius(800f);
        glow.setColors(new int[]{
                adjustAlpha(ThemeColors.ACCENT, 0.15f),
                0x00000000
        });

        // position glow (top center)
        glow.setBounds(-400, -400, 1200, 600);

        Drawable[] layers = new Drawable[]{
                mainGradient,
                glow
        };

        return new LayerDrawable(layers);
    }

    // ===============================
    // HELPER: ALPHA CONTROL
    // ===============================
    public static int adjustAlpha(int color, float factor) {
        int alpha = Math.round(android.graphics.Color.alpha(color) * factor);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    public static Drawable createGlassPanel() {

        GradientDrawable panel = new GradientDrawable();
        panel.setShape(GradientDrawable.RECTANGLE);

        // 🟣 Card background (glass look)
        panel.setColor(adjustAlpha(ThemeColors.CARD_BG, 0.85f));

        // 🟣 Accent stroke
        panel.setStroke(
                1,
                adjustAlpha(ThemeColors.ACCENT, 0.45f)
        );

        panel.setCornerRadius(28f);

        return panel;
    }
    public static Drawable createXpProgressDrawable() {

        // Background track
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(adjustAlpha(ThemeColors.ACCENT_DARK, 0.25f));
        bg.setCornerRadius(20f);

        // Progress fill
        GradientDrawable progress = new GradientDrawable();
        progress.setColor(ThemeColors.ACCENT);
        progress.setCornerRadius(20f);

        Drawable[] layers = new Drawable[]{
                bg,
                progress
        };

        LayerDrawable layerDrawable = new LayerDrawable(layers);

        // IMPORTANT: IDs
        layerDrawable.setId(0, android.R.id.background);
        layerDrawable.setId(1, android.R.id.progress);

        return layerDrawable;
    }


}
