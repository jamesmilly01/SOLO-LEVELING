package com.example.solo_leveling; // change if different

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.solo_leveling.models.ApiClient;
import com.example.solo_leveling.api.GeminiAPI;
import com.example.solo_leveling.models.GeminiRequest;
import com.example.solo_leveling.models.GeminiResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.firebase.auth.FirebaseAuth;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private LinearLayout questsContainer;
    private SharedPreferences prefs;
    private static final String PREFS = "solo_quests_v1";
    private static final String KEY_JSON = "quests_json";
    private static final String KEY_TS = "quests_ts";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboardactivity);

        questsContainer = findViewById(R.id.questsContainer);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        loadOrGenerateQuests();
    }

    private void loadOrGenerateQuests() {
        long last = prefs.getLong(KEY_TS, 0);
        long now = System.currentTimeMillis();

        String savedJson = prefs.getString(KEY_JSON, null);
        if (savedJson != null && (now - last) < DAY_MS) {
            // load cached quests
            loadQuestsFromJson(savedJson);
            Log.d(TAG, "Loaded quests from cache");
            return;
        }

        // else fetch from Gemini (or fallback)
        callGeminiForQuests();
    }

    private void loadQuestsFromJson(String json) {
        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Map<String, String>>>() {}.getType();
            List<Map<String, String>> list = gson.fromJson(json, listType);
            if (list == null || list.isEmpty()) {
                loadPredefinedQuests();
                return;
            }
            populateQuestsUI(list);
        } catch (Exception e) {
            e.printStackTrace();
            loadPredefinedQuests();
        }
    }

    private void loadPredefinedQuests() {
        List<Map<String, String>> list = new ArrayList<>();
        list.add(makeQuest("Run 3 KM", "Improve stamina & burn calories."));
        list.add(makeQuest("50 Pushups", "Chest + shoulder strength."));
        list.add(makeQuest("15 min Meditation", "Mental clarity & calm."));
        list.add(makeQuest("Solve 1 coding problem", "Sharpen your coding mind."));
        populateQuestsUI(list);
        saveQuestsLocally(list);
    }

    private Map<String, String> makeQuest(String title, String desc) {
        Map<String, String> m = new HashMap<>();
        m.put("title", title);
        m.put("desc", desc);
        return m;
    }

    private void populateQuestsUI(List<Map<String, String>> quests) {
        questsContainer.removeAllViews();
        for (Map<String, String> q : quests) {
            String t = q.get("title");
            String d = q.get("desc");
            View v = createQuestCard(t, d);
            questsContainer.addView(v);
        }
    }

    private View createQuestCard(String title, String desc) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(getDrawable(R.drawable.glass_panel));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(17f);
        t.setTextColor(Color.WHITE);
        t.setTypeface(Typeface.DEFAULT_BOLD);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextColor(Color.LTGRAY);

        card.addView(t);
        card.addView(d);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, dpToPx(10), 0, 0);
        card.setLayoutParams(lp);

        return card;
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    // ---------------- Gemini call ----------------
    private void callGeminiForQuests() {
        // safety: ensure user signed in
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            loadPredefinedQuests();
            return;
        }

        String apiKey = BuildConfig.GEMINI_API_KEY;
        if (apiKey == null || apiKey.isEmpty()) {
            Log.w(TAG, "No API key found in BuildConfig");
            loadPredefinedQuests();
            return;
        }

        // Prompt — keep concise and ask for JSON array
        String prompt = "Generate 4 daily quests in JSON array format. Each item must have keys 'title' and 'desc'."
                + " Make mix of physical and mental tasks, difficulty medium. Example output: "
                + "[{\"title\":\"Run 3 KM\",\"desc\":\"...\"}, ...]";

        GeminiRequest request = new GeminiRequest(prompt);
        Retrofit retrofit = ApiClient.getRetrofit();
        GeminiAPI api = retrofit.create(GeminiAPI.class);
        Call<GeminiResponse> call = api.generate(apiKey, request);
        call.enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Log.w(TAG, "Gemini response not successful");
                    loadPredefinedQuests();
                    return;
                }
                try {
                    // extract text blob from first candidate
                    String text = response.body().candidates.get(0).content.parts.get(0).text;
                    Log.d(TAG, "Gemini text: " + text);

                    // sometimes the model wraps code block ```json ... ```
                    String json = extractJsonArrayFromText(text);
                    if (json == null) {
                        // fallback: try to parse whole text
                        json = text;
                    }
                    // try parse & display
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<Map<String, String>>>() {}.getType();
                    List<Map<String, String>> list = gson.fromJson(json, listType);
                    if (list == null || list.isEmpty()) {
                        loadPredefinedQuests();
                        return;
                    }
                    populateQuestsUI(list);
                    saveQuestsLocally(list);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    loadPredefinedQuests();
                }
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                t.printStackTrace();
                loadPredefinedQuests();
            }
        });
    }

    // Try to find JSON array substring inside text (handles code-block wrappers)
    private String extractJsonArrayFromText(String text) {
        if (text == null) return null;
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start != -1 && end != -1 && end > start) {
            return text.substring(start, end + 1);
        }
        return null;
    }

    private void saveQuestsLocally(List<Map<String, String>> list) {
        Gson gson = new Gson();
        String json = gson.toJson(list);
        prefs.edit()
                .putString(KEY_JSON, json)
                .putLong(KEY_TS, System.currentTimeMillis())
                .apply();
    }
}
