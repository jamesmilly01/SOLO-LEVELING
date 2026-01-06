package com.example.solo_leveling.Ads;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.*;
import com.google.android.gms.ads.rewarded.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RewardedAdManager {

    // ================= MODES =================
    public enum Mode {
        LIMITED,    // Store fragment (daily 5)
        UNLIMITED   // Personal quests (no limit)
    }

    private static final int DAILY_LIMIT = 5;
    private static final String PREFS = "ads_prefs";

    private RewardedAd rewardedAd;
    private final Context context;
    private final SharedPreferences prefs;
    private final Mode mode;

    // ✅ TEST AD ID
    private static final String AD_UNIT_ID =
            "ca-app-pub-3940256099942544/5224354917";

    // ================= CONSTRUCTOR =================
    public RewardedAdManager(Context context, Mode mode) {
        this.context = context;
        this.mode = mode;
        this.prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        MobileAds.initialize(context);

        if (mode == Mode.LIMITED) {
            resetIfNewDay();
        }

        loadAd();
    }

    // ================= DATE =================

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
    }

    private void resetIfNewDay() {
        String saved = prefs.getString("ads_last_date", "");
        if (!today().equals(saved)) {
            prefs.edit()
                    .putInt("ads_watched_today", 0)
                    .putString("ads_last_date", today())
                    .apply();
        }
    }

    // ================= LOAD AD =================

    private void loadAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        RewardedAd.load(
                context,
                AD_UNIT_ID,
                adRequest,
                new RewardedAdLoadCallback() {

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        rewardedAd = ad;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        rewardedAd = null;
                    }
                }
        );
    }

    // ================= SHOW AD =================

    public void showAd(Activity activity, Runnable onAdCompleted) {

        // 🔒 DAILY LIMIT (ONLY FOR STORE)
        if (mode == Mode.LIMITED) {

            resetIfNewDay();

            int watched = prefs.getInt("ads_watched_today", 0);
            if (watched >= DAILY_LIMIT) {
                Toast.makeText(
                        context,
                        "Daily ad limit reached (5/5)",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
        }

        if (rewardedAd == null) {
            Toast.makeText(
                    context,
                    "Ad not ready, try again",
                    Toast.LENGTH_SHORT
            ).show();
            loadAd();
            return;
        }

        rewardedAd.setFullScreenContentCallback(
                new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        rewardedAd = null;
                        loadAd();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(
                            @NonNull AdError adError) {
                        rewardedAd = null;
                        loadAd();
                    }
                });

        rewardedAd.show(activity, rewardItem -> {

            // ✅ COUNT ONLY IF LIMITED
            if (mode == Mode.LIMITED) {
                int watched = prefs.getInt("ads_watched_today", 0);
                prefs.edit()
                        .putInt("ads_watched_today", watched + 1)
                        .apply();
            }

            // ✅ CALLBACK ONLY (NO REWARD LOGIC HERE)
            if (onAdCompleted != null) {
                onAdCompleted.run();
            }
        });
    }

    // 🔁 Optional simple call
    public void showAd(Activity activity) {
        showAd(activity, null);
    }
}
