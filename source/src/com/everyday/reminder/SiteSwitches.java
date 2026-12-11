package com.everyday.reminder;

import android.view.MenuItem;

/** Turns one site's notification on or off from the independent-switch submenu, and applies it at once. */
final class SiteSwitches {
    private SiteSwitches() {
    }

    static void toggle(MainActivity activity, MenuItem item, int site) {
        boolean next = !SiteStore.notifyOn(activity, site);
        Core.prefs(activity).edit().putBoolean(SiteStore.notifyKey(site), next).apply();
        item.setChecked(next);
        if (!Core.isPaused(activity)) {
            Core.syncSite(activity.getApplicationContext(), site);
        }
    }
}
