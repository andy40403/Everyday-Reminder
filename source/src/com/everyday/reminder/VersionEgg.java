package com.everyday.reminder;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

/** Easter egg on the version line: a digit-sum toast and a burst of fireworks inside the panel on the fifth tap. */
final class VersionEgg {
    private static final int FIREWORKS_TAP = 5;
    private static final long COOLDOWN_MS = 3000L;
    private static final long IDLE_MS = 3000L;
    /** Bursts start within (sum / 10) seconds, i.e. sum * 100 ms. */
    private static final long BURST_WINDOW_PER_UNIT_MS = 100L;
    private static final Random RANDOM = new Random();
    private static final Runnable CANCEL_TOASTS = new Runnable() {
        @Override
        public void run() {
            Feedback.cancelToasts();
        }
    };

    private VersionEgg() {
    }

    static void onTap(MainActivity activity, ViewGroup window, View panel, float density, String versionName,
                      TextView line) {
        if (cooling(activity)) {
            return;
        }
        Haptics.pulse(activity);
        activity.versionTaps++;
        int taps = activity.versionTaps;
        window.removeCallbacks(CANCEL_TOASTS);
        window.postDelayed(CANCEL_TOASTS, IDLE_MS);
        if (taps < FIREWORKS_TAP) {
            return;
        }
        if (taps == FIREWORKS_TAP) {
            scheduleBursts(activity, window, panel, density, digitSum(versionName));
            Feedback.toast(activity, sumMessage(versionName), Toast.LENGTH_SHORT);
            activity.eggShownAt = SystemClock.elapsedRealtime();
            showFiredLine(activity, window, line, versionName);
        } else {
            Feedback.toast(activity, EverydayApp.s(R.string.str_egg_more), Toast.LENGTH_SHORT);
        }
    }

    /** Shows the fired count on the version line until the last burst has finished, then restores it. */
    private static void showFiredLine(final MainActivity activity, ViewGroup window, final TextView line,
                                      final String versionName) {
        final Object token = activity.eggToken;
        int total = digitSum(versionName);
        line.setText(EverydayApp.s(R.string.str_egg_fired, total));
        window.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity.eggToken == token) {
                    line.setText(EverydayApp.s(R.string.str_about_version, versionName));
                }
            }
        }, total * BURST_WINDOW_PER_UNIT_MS + Fireworks.DURATION_MS);
    }

    /** One burst per unit of the sum, each starting at a random time and place inside the panel. */
    private static void scheduleBursts(MainActivity activity, final ViewGroup window, View panel,
                                       final float density, int total) {
        final Object token = activity.eggToken;
        for (int i = 0; i < total; i++) {
            long delay = Math.round(RANDOM.nextFloat() * total * BURST_WINDOW_PER_UNIT_MS);
            final float[] at = randomPointIn(panel);
            window.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (activity.eggToken == token) {
                        Fireworks.burstAt(at[0], at[1], window, density);
                    }
                }
            }, delay);
        }
    }

    private static float[] randomPointIn(View panel) {
        int[] origin = new int[2];
        panel.getLocationOnScreen(origin);
        return new float[] {
            origin[0] + RANDOM.nextFloat() * panel.getWidth(),
            origin[1] + RANDOM.nextFloat() * panel.getHeight()
        };
    }

    private static boolean cooling(MainActivity activity) {
        return activity.eggShownAt != 0L && SystemClock.elapsedRealtime() - activity.eggShownAt < COOLDOWN_MS;
    }

    static int digitSum(String versionName) {
        int sum = 0;
        for (int i = 0; i < versionName.length(); i++) {
            char c = versionName.charAt(i);
            if (Character.isDigit(c)) {
                sum += Character.digit(c, 10);
            }
        }
        return sum;
    }

    static String sumMessage(String versionName) {
        StringBuilder terms = new StringBuilder();
        for (int i = 0; i < versionName.length(); i++) {
            char c = versionName.charAt(i);
            if (!Character.isDigit(c)) {
                continue;
            }
            if (terms.length() > 0) {
                terms.append('+');
            }
            terms.append(Character.digit(c, 10));
        }
        return terms + "=" + digitSum(versionName);
    }
}
