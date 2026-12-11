package com.everyday.reminder;

import android.view.MenuItem;

/** Handles the menu entries that switch an appearance or layout option on and off. */
final class MenuToggles {
    private static final boolean DEFAULT_ON = true;
    private static final int FIRST_SITE = 1;

    private MenuToggles() {
    }

    static boolean handle(MainActivity activity, MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_show_pkg) {
            toggleShowPackage(activity, item);
            return true;
        }
        if (IndependentSwitchMenu.isItem(itemId)) {
            SiteSwitches.toggle(activity, item, IndependentSwitchMenu.siteOf(itemId));
            return true;
        }
        return false;
    }

    private static void toggleShowPackage(MainActivity activity, MenuItem item) {
        boolean next = !Core.prefs(activity).getBoolean(Prefs.SHOW_PKG, DEFAULT_ON);
        Core.prefs(activity).edit().putBoolean(Prefs.SHOW_PKG, next).apply();
        item.setChecked(next);
        refreshUrlFields(activity);
    }

    private static void refreshUrlFields(MainActivity activity) {
        for (int site = FIRST_SITE; site <= SiteRoster.count(activity); site++) {
            SiteFields.applyUrlDisplay(activity, site);
        }
    }
}
