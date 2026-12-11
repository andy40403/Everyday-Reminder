package com.everyday.reminder;

import android.view.Menu;
import android.view.MenuItem;

/** Builds the options menu when it is created and brings its items up to date each time it opens. */
final class OptionsMenuSetup {

    private OptionsMenuSetup() {
    }

    static void create(MainActivity activity, Menu menu) {
        MenuItem trigger = menu.add(Menu.NONE, OverflowPopup.TRIGGER_ITEM_ID, Menu.NONE, "");
        OverflowPopup.tintTrigger(activity, trigger);
        trigger.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
    }

    static void prepare(MainActivity activity, Menu menu) {
        MenuItem refresh = menu.findItem(R.id.menu_refresh_icon);
        if (refresh != null) {
            refresh.setEnabled(SiteUrls.anyUrlSet(activity));
        }
        MenuItem edit = menu.findItem(R.id.menu_edit);
        if (edit != null) {
            edit.setEnabled(SiteRoster.count(activity) > 0);
        }
        applyTitles(menu);
        MenuItem independent = menu.findItem(R.id.menu_independent);
        if (independent != null) {
            independent.setEnabled(SiteRoster.count(activity) > 0);
        }
        IndependentSwitchMenu.rebuild(activity, menu);
        EditStatusMenu.rebuild(activity, menu);
        MenuCheckStates.checkPrepareItems(activity, menu);
        MenuCheckStates.applyCloseTitle(menu);
    }

    private static void applyTitles(Menu menu) {
        setTitle(menu, R.id.menu_independent, R.string.str_independent_switch);
        setTitle(menu, R.id.menu_edit, R.string.str_60);
        setTitle(menu, R.id.menu_show_pkg, R.string.str_66);
        setTitle(menu, R.id.menu_refresh_icon, R.string.str_69);
        setTitle(menu, R.id.menu_renotify, R.string.str_70);
        setTitle(menu, R.id.menu_about, R.string.str_43);
    }

    private static void setTitle(Menu menu, int itemId, int stringId) {
        MenuItem item = menu.findItem(itemId);
        if (item != null) {
            item.setTitle(EverydayApp.s(stringId));
        }
    }

}
