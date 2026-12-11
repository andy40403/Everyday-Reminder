package com.everyday.reminder;

import android.content.Context;

enum ViewMode {
    DAY(R.string.str_completion_day),
    WEEK(R.string.str_completion_week),
    MONTH(R.string.str_completion_month),
    YEAR(R.string.str_completion_year);

    private final int labelRes;

    ViewMode(int labelRes) {
        this.labelRes = labelRes;
    }

    int labelRes() {
        return labelRes;
    }

    boolean downloadable() {
        return this != DAY;
    }

    static ViewMode current(Context context) {
        String stored = Core.prefs(context).getString(Prefs.COMPLETION_VIEW, DAY.name());
        for (ViewMode mode : values()) {
            if (mode.name().equals(stored)) {
                return mode;
            }
        }
        return DAY;
    }

    static void choose(Context context, ViewMode mode) {
        Core.prefs(context).edit().putString(Prefs.COMPLETION_VIEW, mode.name()).apply();
    }
}
