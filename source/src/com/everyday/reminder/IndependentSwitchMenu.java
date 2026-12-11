package com.everyday.reminder;

import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;

/** Rebuilds the independent-switch submenu: one checkable entry per site, showing whether it may notify. */
final class IndependentSwitchMenu {
    static final int ID_BASE = 3000;
    private static final int FIRST_SITE = 1;
    private static final int GROUP_ID = 0;

    private IndependentSwitchMenu() {
    }

    static void rebuild(MainActivity activity, Menu menu) {
        MenuItem switchItem = menu.findItem(R.id.menu_independent);
        if (switchItem == null || switchItem.getSubMenu() == null) {
            return;
        }
        SubMenu submenu = switchItem.getSubMenu();
        submenu.clear();
        for (int site = FIRST_SITE; site <= SiteRoster.count(activity); site++) {
            addSiteItem(activity, submenu, site);
        }
    }

    static boolean isItem(int itemId) {
        return itemId > ID_BASE && itemId <= ID_BASE + SiteRoster.MAX_COUNT;
    }

    static int siteOf(int itemId) {
        return itemId - ID_BASE;
    }

    private static void addSiteItem(MainActivity activity, SubMenu submenu, int site) {
        Context context = activity;
        String title = Core.prefs(context).getString(SiteStore.titleKey(site), "").trim();
        String url = Core.prefs(context).getString(SiteStore.urlKey(site), "").trim();
        boolean empty = title.isEmpty() && url.isEmpty();
        MenuItem item = submenu.add(GROUP_ID, ID_BASE + site, site,
                EditStatusMenu.displayTitle(context, title, url));
        item.setCheckable(true);
        item.setChecked(!empty && SiteStore.notifyOn(context, site));
        item.setEnabled(!empty);
    }
}
