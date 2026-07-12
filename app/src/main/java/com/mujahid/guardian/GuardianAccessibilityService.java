package com.mujahid.guardian;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class GuardianAccessibilityService extends AccessibilityService {
    private static final long MIN_DRIFT_MINUTES = 5;

    private String currentPackage = "";
    private long currentPackageSince = System.currentTimeMillis();
    private String lastProductivePackage = "";
    private long lastFocusMinutes = 0;
    private String activeDriftPackage = "";
    private long activeDriftSince = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || event.getPackageName() == null) {
            return;
        }

        String nextPackage = event.getPackageName().toString();
        if (nextPackage.equals(getPackageName()) || nextPackage.equals(currentPackage)) {
            return;
        }

        GuardianStore store = new GuardianStore(this);
        long now = System.currentTimeMillis();
        long minutesInPreviousPackage = Math.max(1, (now - currentPackageSince) / 60_000);

        if (store.containsKeyword("productive", currentPackage)) {
            lastProductivePackage = currentPackage;
            lastFocusMinutes = minutesInPreviousPackage;
            activeDriftPackage = "";
            activeDriftSince = 0;
        }

        if (store.containsKeyword("distractions", nextPackage) && !lastProductivePackage.isEmpty()) {
            if (!nextPackage.equals(activeDriftPackage)) {
                activeDriftPackage = nextPackage;
                activeDriftSince = now;
            }

            long driftMinutes = Math.max(MIN_DRIFT_MINUTES, (now - activeDriftSince) / 60_000);
            GuardianHarness.Result result = GuardianHarness.evaluate(
                    this,
                    lastProductivePackage,
                    nextPackage,
                    lastFocusMinutes,
                    driftMinutes
            );

            if (result.shouldFire) {
                OverlayNotifier.show(this, result.text);
            }
        }

        currentPackage = nextPackage;
        currentPackageSince = now;
    }

    @Override
    public void onInterrupt() {
        // Guardian does not maintain spoken/audio feedback, so there is nothing to interrupt.
    }
}
