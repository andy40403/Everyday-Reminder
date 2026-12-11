package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;

final class SiteRoster {
    static final int DEFAULT_COUNT = 2;
    static final int SOFT_COUNT = 8;
    static final int MAX_COUNT = 25;

    private SiteRoster() {
    }

    static void initializeIfNeeded(Context context) {
        SharedPreferences prefs = Core.prefs(context);
        if (!prefs.contains(Prefs.SITE_COUNT)) {
            prefs.edit().putInt(Prefs.SITE_COUNT, DEFAULT_COUNT).commit();
        }
    }

    static void setCount(Context context, int count) {
        Core.prefs(context).edit().putInt(Prefs.SITE_COUNT, count).commit();
    }

    static int count(Context context) {
        return Core.prefs(context).getInt(Prefs.SITE_COUNT, DEFAULT_COUNT);
    }
}
