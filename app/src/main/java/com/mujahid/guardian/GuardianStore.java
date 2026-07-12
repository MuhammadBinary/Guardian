package com.mujahid.guardian;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.LocalDate;
import java.util.Locale;

public final class GuardianStore {
    private static final String PREFS = "guardian";

    private final SharedPreferences prefs;

    public GuardianStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        seedDefaults();
        resetDailyCountersIfNeeded();
    }

    private void seedDefaults() {
        if (prefs.contains("mission")) {
            return;
        }

        prefs.edit()
                .putString("name", "Muhammad")
                .putString("mission", "Build AI that matters.")
                .putString("productive", "youtube,notion,chrome,drive,docs,pdf,reader")
                .putString("distractions", "tiktok,instagram,shorts,reddit,x,facebook,snapchat")
                .putString("promise", "")
                .putString("last_counter_date", LocalDate.now().toString())
                .putInt("drifts", 0)
                .apply();
    }

    private void resetDailyCountersIfNeeded() {
        String today = LocalDate.now().toString();
        String stored = prefs.getString("last_counter_date", today);
        if (!today.equals(stored)) {
            prefs.edit()
                    .putString("last_counter_date", today)
                    .putInt("drifts", 0)
                    .apply();
        }
    }

    public String name() {
        return prefs.getString("name", "Muhammad");
    }

    public String mission() {
        return prefs.getString("mission", "Build AI that matters.");
    }

    public String promise() {
        return prefs.getString("promise", "").trim();
    }

    public String get(String key) {
        return prefs.getString(key, "");
    }

    public boolean containsKeyword(String key, String packageOrName) {
        if (packageOrName == null) {
            return false;
        }

        String haystack = packageOrName.toLowerCase(Locale.US);
        String[] keywords = prefs.getString(key, "").toLowerCase(Locale.US).split(",");
        for (String rawKeyword : keywords) {
            String keyword = rawKeyword.trim();
            if (!keyword.isEmpty() && haystack.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public int driftsToday() {
        return prefs.getInt("drifts", 0);
    }

    public void recordDrift() {
        prefs.edit().putInt("drifts", driftsToday() + 1).apply();
    }

    public void save(
            String name,
            String mission,
            String productive,
            String distractions,
            String promise
    ) {
        prefs.edit()
                .putString("name", name.trim().isEmpty() ? "Muhammad" : name.trim())
                .putString("mission", mission.trim().isEmpty() ? "Build AI that matters." : mission.trim())
                .putString("productive", productive)
                .putString("distractions", distractions)
                .putString("promise", promise.trim())
                .apply();
    }
}
