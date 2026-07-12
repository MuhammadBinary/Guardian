package com.mujahid.guardian;

import android.content.Context;

public final class GuardianHarness {
    private GuardianHarness() {
    }

    public static final class Result {
        public final boolean shouldFire;
        public final String text;
        public final String level;
        public final String tone;
        public final double confidence;

        Result(boolean shouldFire, String text, String level, String tone, double confidence) {
            this.shouldFire = shouldFire;
            this.text = text;
            this.level = level;
            this.tone = tone;
            this.confidence = confidence;
        }
    }

    public static Result evaluate(
            Context context,
            String productiveApp,
            String driftApp,
            long focusMinutes,
            long driftMinutes
    ) {
        GuardianStore store = new GuardianStore(context);
        boolean knownDistraction = store.containsKeyword("distractions", driftApp);
        boolean hasPromise = !store.promise().isEmpty();
        int previousDrifts = store.driftsToday();

        double confidence = 0.32;
        confidence += knownDistraction ? 0.30 : 0.05;
        confidence += focusMinutes < 15 ? 0.18 : 0.0;
        confidence += hasPromise ? 0.18 : 0.0;
        confidence += Math.min(0.24, previousDrifts * 0.08);

        if (focusMinutes >= 60 && driftMinutes < 12) {
            confidence -= 0.22;
        }

        if (driftMinutes < 5 || confidence < 0.35) {
            return new Result(false, "", "SILENCE", "silence", confidence);
        }

        String level = selectLevel(driftMinutes, previousDrifts);
        String tone = selectTone(store, knownDistraction, level, previousDrifts);
        String text = writeLine(store, productiveApp, driftApp, focusMinutes, driftMinutes, tone);

        store.recordDrift();
        return new Result(true, text, level, tone, confidence);
    }

    private static String selectLevel(long driftMinutes, int previousDrifts) {
        if (driftMinutes >= 35) {
            return "CRISIS";
        }
        if (driftMinutes >= 15 || previousDrifts >= 2) {
            return "CONFRONTATION";
        }
        return "WHISPER";
    }

    private static String selectTone(
            GuardianStore store,
            boolean knownDistraction,
            String level,
            int previousDrifts
    ) {
        if (!store.promise().isEmpty()) {
            return "echo";
        }
        if ("CRISIS".equals(level)) {
            return "specter";
        }
        if (knownDistraction) {
            return "shadow";
        }
        if (previousDrifts > 1) {
            return "rival";
        }
        return "ledger";
    }

    private static String writeLine(
            GuardianStore store,
            String productiveApp,
            String driftApp,
            long focusMinutes,
            long driftMinutes,
            String tone
    ) {
        String productive = label(productiveApp);
        String drift = label(driftApp);

        switch (tone) {
            case "echo":
                return "You said: “" + store.promise() + ".” " + driftMinutes
                        + " minutes later, " + drift + " has the room.";
            case "specter":
                return "This is the part tonight remembers: " + driftMinutes
                        + " minutes in " + drift + ", while " + store.mission() + " waited.";
            case "shadow":
                return focusMinutes + " minutes in " + productive + ". Then " + drift
                        + ". The record is that simple.";
            case "rival":
                return "Someone with the same ambition is still working. You are "
                        + driftMinutes + " minutes into " + drift + ".";
            default:
                return driftMinutes
                        + " minutes is not a collapse. It is a price, and it is being paid now.";
        }
    }

    private static String label(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "the feed";
        }

        String trimmed = value.trim();
        int dot = trimmed.lastIndexOf('.');
        if (dot >= 0 && dot < trimmed.length() - 1) {
            return trimmed.substring(dot + 1);
        }
        return trimmed;
    }
}
