package com.everyday.reminder;

import android.view.MenuItem;
import android.widget.Toast;

/** Handles the menu entries that run an action: icon refresh, site completion, renotify, about, close, and browser choice. */
final class MenuCommands {
    private static final int KEEP_MENU_OPEN_MAX_SITES = 5;

    private MenuCommands() {
    }

    static boolean handle(MainActivity activity, MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_refresh_icon) {
            refreshAll(activity);
            return true;
        }
        if (isSiteItem(itemId)) {
            toggleSiteDone(activity, itemId - EditStatusMenu.ID_BASE);
            if (SiteRoster.count(activity) > KEEP_MENU_OPEN_MAX_SITES) {
                reopenMenuAfterToggle(activity);
            }
            return true;
        }
        if (itemId == R.id.menu_renotify) {
            toggleRenotify(activity, item);
            return true;
        }
        if (itemId == R.id.menu_about) {
            MoreFeaturesDialog.show(activity);
            return true;
        }
        if (itemId == R.id.menu_close) {
            ConfirmCloseDialog.show(activity);
            return true;
        }
        return false;
    }

    private static void reopenMenuAfterToggle(final MainActivity activity) {
        activity.getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                OverflowPopup.showFromTrigger(activity);
            }
        });
    }

    private static boolean isSiteItem(int itemId) {
        return itemId >= EditStatusMenu.ID_BASE && itemId < EditStatusMenu.ID_LIMIT;
    }


    private static void refreshAll(MainActivity activity) {
        if (SiteUrls.anyUrlSet(activity)) {
            SiteIcons.refreshIconsForced(activity);
        }
    }

    private static void toggleSiteDone(MainActivity activity, int site) {
        if (SiteCompletion.isDone(activity, site)) {
            SiteCompletion.markNotDone(activity, site);
            LogStore.append(activity, LogEvent.EDIT_CANCEL, Core.siteLabel(activity, site));
        } else {
            SiteCompletion.markDone(activity, site);
            LogStore.append(activity, LogEvent.EDIT_DONE, Core.siteLabel(activity, site));
        }
    }

    private static void toggleRenotify(MainActivity activity, MenuItem item) {
        boolean on = !Core.renotifyOn(activity);
        Core.prefs(activity).edit().putBoolean(Prefs.RENOTIFY, on).apply();
        item.setChecked(on);
        if (on) {
            Core.sync(activity);
        } else {
            Feedback.toast(activity, EverydayApp.s(R.string.str_29), Toast.LENGTH_LONG);
        }
    }

    static void selectBrowser(MainActivity activity, int index) {
        String packageName = activity.browsers.packages()[index];
        Core.prefs(activity).edit()
                .putString(Prefs.BROWSER, packageName)
                .putString(Prefs.BROWSER_LABEL, activity.browsers.labelAt(index))
                .commit();
        activity.invalidateOptionsMenu();
    }
}
