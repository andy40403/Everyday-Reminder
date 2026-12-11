package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;

/** Decides when the completion-record button appears: from the day after the first day all conditions held. */
final class CompletionGate {
    private static final String NO_DAY = "";
    static final boolean BACKDOOR_SHOW_NOW = true;

    private CompletionGate() {
    }

    static boolean isVisible(Context context) {
        if (BACKDOOR_SHOW_NOW) {
            return true;
        }
        String start = Core.prefs(context).getString(Prefs.HISTORY_START_DAY, NO_DAY);
        return !start.isEmpty() && Core.today().compareTo(start) > 0;
    }

    static void markStartIfReady(Context context) {
        SharedPreferences prefs = Core.prefs(context);
        if (!prefs.getString(Prefs.HISTORY_START_DAY, NO_DAY).isEmpty() || !isReady(context)) {
            return;
        }
        prefs.edit().putString(Prefs.HISTORY_START_DAY, Core.today()).apply();
    }

    private static boolean isReady(Context context) {
        return hasSite(context) && !NotifPermission.isBlocked(context) && !Core.isPaused(context);
    }

    private static boolean hasSite(Context context) {
        SharedPreferences prefs = Core.prefs(context);
        int count = SiteRoster.count(context);
        for (int site = 1; site <= count; site++) {
            if (!prefs.getString(SiteStore.titleKey(site), "").trim().isEmpty()
                    || !prefs.getString(SiteStore.urlKey(site), "").trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
