package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
final class Core {
    static final String ACTION_DISMISSED = "com.everyday.reminder.DISMISSED";
    static final String ACTION_DONE = "com.everyday.reminder.DONE";
    static final String ACTION_MIDNIGHT = "com.everyday.reminder.MIDNIGHT";
    static final int BROWSER_ID_BASE = 1000;
    static final String EXTRA_SITE = "site";
    private static volatile boolean syncDirty = true;

    /* loaded from: classes.dex */
    private Core() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static SharedPreferences prefs(Context context) {
        return Prefs.of(context);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean isApp(Context context, int i) {
        return SiteStore.isApp(context, i);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String labelFor(Context context, String str) {
        try {
            PackageManager packageManager = context.getPackageManager();
            return packageManager.getApplicationLabel(packageManager.getApplicationInfo(str, 0)).toString();
        } catch (Exception e) {
            return str;
        }
    }

    static String fallbackTitle() {
        return EverydayApp.s(R.string.str_13);
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void sync(Context context) {
        Context applicationContext = context.getApplicationContext();
        syncDirty = false;
        checkVersion(applicationContext);
        if (!isPaused(applicationContext)) {
            SharedPreferences prefs = prefs(applicationContext);
            String str = today();
            for (int i = 1; i <= SiteRoster.count(applicationContext); i++) {
                Notifier.ensureChannel(applicationContext, i);
                SiteCompletion.reconcile(applicationContext, i, prefs, str);
            }
            Alarms.scheduleMidnight(applicationContext);
            prefs(applicationContext).edit().putString(Prefs.LAST_SYNC_DAY, today()).apply();
            return;
        }
        closeReminders(applicationContext);
    }

    static void checkVersion(Context context) {
        try {
            String str = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            SharedPreferences prefs = prefs(context);
            String string = prefs.getString(Prefs.LAST_VERSION, "");
            if (!str.equals(string)) {
                Alarms.retireEnhancedBackup(context);
                LogStore.append(context, string.isEmpty() ? LogEvent.INSTALL : LogEvent.UPDATE, str);
                prefs.edit().putString(Prefs.LAST_VERSION, str).apply();
            }
        } catch (PackageManager.NameNotFoundException e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void syncSite(Context context, int i) {
        syncDirty = true;
        Context applicationContext = context.getApplicationContext();
        if (!isPaused(applicationContext)) {
            Notifier.ensureChannel(applicationContext, i);
            SiteCompletion.reconcile(applicationContext, i, prefs(applicationContext), today());
        } else {
            prefs(applicationContext).edit().putBoolean(Prefs.PAUSED, false).commit();
            sync(applicationContext);
        }
    }

    static String ident(Context context, int i) {
        SharedPreferences prefs = prefs(context);
        return (prefs.getBoolean(SiteStore.appKey(i), false) ? "A:" : "U:") + prefs.getString(SiteStore.urlKey(i), "").trim();
    }

    public static void migrateCompletion(Context context) {
        Context applicationContext = context.getApplicationContext();
        SharedPreferences prefs = prefs(applicationContext);
        if (!prefs.getBoolean(Prefs.MIGR_DONEID, false)) {
            for (int i = 1; i <= SiteRoster.count(applicationContext); i++) {
                String day = prefs.getString(SiteStore.doneKey(i), "");
                if (!day.isEmpty() && day.equals(today())) {
                    DoneLedger.add(applicationContext, day, ident(applicationContext, i));
                }
            }
            prefs.edit().putBoolean(Prefs.MIGR_DONEID, true).commit();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void markDirty() {
        syncDirty = true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void syncIfDirty(Context context) {
        Context applicationContext = context.getApplicationContext();
        if (syncDirty || !today().equals(prefs(applicationContext).getString(Prefs.LAST_SYNC_DAY, ""))) {
            sync(applicationContext);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String siteLabel(Context context, int i) {
        String trim = prefs(context).getString(SiteStore.titleKey(i), "").trim();
        if (trim.isEmpty()) {
            String trim2 = prefs(context).getString(SiteStore.urlKey(i), "").trim();
            if (!isApp(context, i)) {
                String replaceFirst = trim2.replaceFirst("^[a-zA-Z][a-zA-Z0-9+.\\-]*://", "");
                int indexOf = replaceFirst.indexOf('/');
                String host = indexOf >= 0 ? replaceFirst.substring(0, indexOf) : replaceFirst;
                return host.isEmpty() ? trim2 : host;
            }
            return trim2;
        }
        return trim;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean renotifyOn(Context context) {
        return prefs(context).getBoolean(Prefs.RENOTIFY, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean canRenotify() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean isPaused(Context context) {
        return prefs(context).getBoolean(Prefs.PAUSED, false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void closeReminders(Context context) {
        syncDirty = true;
        Context applicationContext = context.getApplicationContext();
        prefs(applicationContext).edit().putBoolean(Prefs.PAUSED, true).commit();
        LogStore.append(applicationContext, LogEvent.PAUSE_OFF, "");
        cancelAllSites(applicationContext);
        Alarms.cancelAll(applicationContext);
    }

    private static void cancelAllSites(Context context) {
        int count = SiteRoster.count(context);
        for (int site = 1; site <= count; site++) {
            Notifier.cancelSite(context, site);
        }
    }

}
