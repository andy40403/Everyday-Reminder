package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;

final class SiteRenumber {
    private SiteRenumber() {
    }

    static void removeSite(Context context, int removed, int count) {
        Notifier.cancelSite(context, removed);
        SharedPreferences prefs = Core.prefs(context);
        SharedPreferences.Editor edit = prefs.edit();
        for (int i = removed; i < count; i++) {
            copySite(prefs, edit, i + 1, i);
        }
        clearSite(edit, count);
        edit.putInt(Prefs.SITE_COUNT, count - 1);
        edit.commit();
        Notifier.cancelSite(context, count);
        Core.sync(context);
    }

    static void insertSite(Context context, DeletedSite deleted, int count) {
        SharedPreferences prefs = Core.prefs(context);
        SharedPreferences.Editor edit = prefs.edit();
        for (int i = count + 1; i > deleted.site; i--) {
            copySite(prefs, edit, i - 1, i);
        }
        edit.putString(SiteStore.urlKey(deleted.site), deleted.url);
        edit.putString(SiteStore.titleKey(deleted.site), deleted.title);
        edit.putBoolean(SiteStore.appKey(deleted.site), deleted.app);
        edit.putBoolean(SiteStore.notifyKey(deleted.site), deleted.notify);
        edit.putInt(Prefs.SITE_COUNT, count + 1);
        edit.commit();
    }

    private static void copySite(SharedPreferences prefs, SharedPreferences.Editor edit, int from, int to) {
        edit.putString(SiteStore.urlKey(to), prefs.getString(SiteStore.urlKey(from), ""));
        edit.putString(SiteStore.titleKey(to), prefs.getString(SiteStore.titleKey(from), ""));
        edit.putBoolean(SiteStore.appKey(to), prefs.getBoolean(SiteStore.appKey(from), false));
        edit.putBoolean(SiteStore.notifyKey(to), prefs.getBoolean(SiteStore.notifyKey(from), true));
    }

    private static void clearSite(SharedPreferences.Editor edit, int site) {
        edit.remove(SiteStore.urlKey(site));
        edit.remove(SiteStore.titleKey(site));
        edit.remove(SiteStore.appKey(site));
        edit.remove(SiteStore.notifyKey(site));
    }
}
