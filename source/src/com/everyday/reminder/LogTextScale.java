package com.everyday.reminder;

import android.content.Context;

/** Five text-size levels for the log content (date titles, times and entries), kept across restarts. */
final class LogTextScale {
    static final int LEVEL_COUNT = 5;
    private static final int DEFAULT_LEVEL = 2;
    private static final float[] FACTORS = {0.8f, 0.9f, 1.0f, 1.2f, 1.4f};

    private LogTextScale() {
    }

    static int level(Context context) {
        int saved = Core.prefs(context).getInt(Prefs.LOG_TEXT_LEVEL, DEFAULT_LEVEL);
        return Math.max(0, Math.min(LEVEL_COUNT - 1, saved));
    }

    static void setLevel(Context context, int level) {
        Core.prefs(context).edit().putInt(Prefs.LOG_TEXT_LEVEL, level).apply();
    }

    static float factor(Context context) {
        return FACTORS[level(context)];
    }

    static int labelRes(int level) {
        switch (level) {
            case 0:
                return R.string.str_log_scale_0;
            case 1:
                return R.string.str_log_scale_1;
            case 2:
                return R.string.str_log_scale_2;
            case 3:
                return R.string.str_log_scale_3;
            default:
                return R.string.str_log_scale_4;
        }
    }
}
