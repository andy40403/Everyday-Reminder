package com.everyday.reminder;

import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;

/** Rebuilds the edit submenu: one checkable entry per site, showing its title and whether it is done. */
final class EditStatusMenu {
    static final int ID_BASE = 2000;
    static final int ID_LIMIT = ID_BASE + SiteRoster.MAX_COUNT + 1;
    private static final int FIRST_SITE = 1;
    private static final int GROUP_ID = 0;

    private EditStatusMenu() {
    }

    static void rebuild(MainActivity activity, Menu menu) {
        Context context = activity;
        MenuItem editItem = menu.findItem(R.id.menu_edit);
        if (editItem == null || editItem.getSubMenu() == null) {
            return;
        }
        SubMenu submenu = editItem.getSubMenu();
        submenu.clear();
        for (int site = FIRST_SITE; site <= SiteRoster.count(context); site++) {
            addSiteItem(activity, submenu, site);
        }
    }

    private static void addSiteItem(MainActivity activity, SubMenu submenu, int site) {
        Context context = activity;
        String title = Core.prefs(context).getString(SiteStore.titleKey(site), "").trim();
        String url = Core.prefs(context).getString(SiteStore.urlKey(site), "").trim();
        boolean empty = title.isEmpty() && url.isEmpty();
        String label = activity.siteRows.get(site - 1).statusLabel;
        String shown = label != null ? label : displayTitle(context, title, url);
        MenuItem item = submenu.add(GROUP_ID, ID_BASE + site, site, shown);
        item.setEnabled(!activity.siteRows.get(site - 1).statusDisabled);
        item.setCheckable(true);
        item.setChecked(SiteCompletion.isDone(context, site));
        item.setEnabled(!empty);
    }

    static String displayTitle(Context context, String title, String url) {
        if (!title.isEmpty()) {
            return title;
        }
        return EverydayApp.s(url.isEmpty() ? R.string.str_80 : R.string.str_31);
    }
}
