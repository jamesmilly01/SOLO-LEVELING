package com.example.solo_leveling;

import static com.example.solo_leveling.ThemeUtils.adjustAlpha;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.solo_leveling.dashboard.fragments.DashboardFragment;
import com.example.solo_leveling.dashboard.fragments.DungeonsFragment;
import com.example.solo_leveling.dashboard.fragments.ProfileFragment;
import com.example.solo_leveling.dashboard.fragments.StoreFragment;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.AdView;


public class DashboardActivity extends AppCompatActivity {

    private TextView tabDashboard, tabDungeons, tabStore, tabAccount;
    private LinearLayout bottomTabs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);  // FIXED

        bottomTabs = findViewById(R.id.bottomTabs);

        tabDashboard = findViewById(R.id.tabDashboard);
        tabDungeons = findViewById(R.id.tabDungeons);
        tabStore = findViewById(R.id.tabStore);
        tabAccount = findViewById(R.id.tabAccount);

        // initial fragment
        replaceFragment(new DashboardFragment());
        selectTabUI(tabDashboard);

        tabDashboard.setOnClickListener(v -> {
            replaceFragment(new DashboardFragment());
            selectTabUI(tabDashboard);
        });

        tabDungeons.setOnClickListener(v -> {
            replaceFragment(new DungeonsFragment());
            selectTabUI(tabDungeons);
        });

        tabStore.setOnClickListener(v -> {
            replaceFragment(new StoreFragment());
            selectTabUI(tabStore);
        });

        tabAccount.setOnClickListener(v -> {
            replaceFragment(new ProfileFragment());
            selectTabUI(tabAccount);
        });
        AdView adView = findViewById(R.id.adView);
        MobileAds.initialize(this, initializationStatus -> {});
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

    }
    private void applyThemeUI() {

        // Bottom bar background (dark glass feel)
        bottomTabs.setBackgroundColor(
                adjustAlpha(ThemeColors.CARD_BG, 0.92f)
        );
    }
    private void replaceFragment(Fragment frag) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, frag)
                .commitAllowingStateLoss();
    }

    private void selectTabUI(TextView selected) {

        TextView[] tabs = new TextView[]{
                tabDashboard, tabDungeons, tabStore, tabAccount
        };

        for (TextView t : tabs) {

            if (t == selected) {
                t.setTextColor(ThemeColors.ACCENT);
                t.setBackgroundColor(
                        adjustAlpha(ThemeColors.ACCENT, 0.18f)
                );
            } else {
                t.setTextColor(adjustAlpha(Color.WHITE, 0.55f));
                t.setBackgroundColor(Color.TRANSPARENT);
            }
        }

    }
    private int adjustAlpha(int color, float factor) {
        int alpha = Math.round(Color.alpha(color) * factor);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }
}
