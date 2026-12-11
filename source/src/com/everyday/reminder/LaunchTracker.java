package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

/** Launch bookkeeping, and the background work scheduled shortly after startup. */
final class LaunchTracker {
    private static final long WARM_UP_DELAY_MS = 1000L;
    private static final long BROWSER_CACHE_DELAY_MS = 1500L;

    private LaunchTracker() {
    }

    /** Marks the app as launched and reports whether this was the very first launch. */
    static boolean recordLaunch(Context context) {
        boolean firstLaunch = !Core.prefs(context).getBoolean(Prefs.LAUNCHED, false);
        Core.prefs(context).edit().putBoolean(Prefs.LAUNCHED, true).apply();
        return firstLaunch;
    }

    static void countLaunch(Context context) {
        int launchCount = Core.prefs(context).getInt(Prefs.LAUNCH_COUNT, 0) + 1;
        SharedPreferences.Editor editor = Core.prefs(context).edit().putInt(Prefs.LAUNCH_COUNT, launchCount);
        editor.apply();
    }

    static void scheduleAfterStart(final MainActivity activity) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                AppCache.warmUpIfNeeded(activity);
            }
        }, WARM_UP_DELAY_MS);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity.browsers.needsRebuild()) {
                    activity.browsers.rebuild(activity);
                }
            }
        }, BROWSER_CACHE_DELAY_MS);
    }
}
