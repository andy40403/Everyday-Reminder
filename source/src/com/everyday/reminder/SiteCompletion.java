package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;

final class SiteCompletion {
    private static final int FIRST_SITE = 1;

    private SiteCompletion() {
    }

    static boolean isDoneFor(Context context, int i, SharedPreferences sharedPreferences, String str) {
        return DoneLedger.has(sharedPreferences, str, Core.ident(context, i));
    }

    static boolean isDone(Context context, int i) {
        return isDoneFor(context, i, Core.prefs(context), Core.today());
    }

    static void markDone(Context context, int i) {
        Core.markDirty();
        Context applicationContext = context.getApplicationContext();
        recordDone(applicationContext, i);
        Core.sync(applicationContext);
    }

    static void markNotDone(Context context, int i) {
        Core.markDirty();
        Context applicationContext = context.getApplicationContext();
        DoneLedger.remove(applicationContext, Core.today(), Core.ident(applicationContext, i));
        CompletionHistory.forget(applicationContext, i);
        Core.sync(applicationContext);
    }

    static void completeOnly(Context context, int i) {
        Core.markDirty();
        if (!isSiteIndex(context, i)) {
            return;
        }
        Context applicationContext = context.getApplicationContext();
        if (!isDone(applicationContext, i)) {
            recordDone(applicationContext, i);
            LogStore.append(applicationContext, LogEvent.NOTIFY_DONE, Core.siteLabel(applicationContext, i));
        }
        Notifier.cancelSite(applicationContext, i);
    }

    static void completeAndOpen(Context context, int i) {
        Core.markDirty();
        if (!isSiteIndex(context, i)) {
            return;
        }
        Context applicationContext = context.getApplicationContext();
        if (Core.prefs(applicationContext).getString(SiteStore.urlKey(i), "").trim().isEmpty()) {
            SiteLauncher.openUrl(applicationContext, "");
            return;
        }
        if (!isDone(applicationContext, i)) {
            recordDone(applicationContext, i);
            LogStore.append(applicationContext, LogEvent.OPEN_DONE, Core.siteLabel(applicationContext, i));
        }
        Notifier.cancelSite(applicationContext, i);
        SiteLauncher.openTarget(applicationContext, i);
    }

    static void reconcile(Context context, int i, SharedPreferences sharedPreferences, String str) {
        if (!SiteStore.notifyOn(context, i) || !DoneLedger.hasTarget(Core.ident(context, i))
                || isDoneFor(context, i, sharedPreferences, str)
                || hasEarlierTwin(context, i)) {
            Notifier.cancelSite(context, i);
        } else {
            Notifier.postSiteNotification(context, i, sharedPreferences);
        }
    }

    private static boolean hasEarlierTwin(Context context, int i) {
        String ident = Core.ident(context, i);
        String title = Core.prefs(context).getString(SiteStore.titleKey(i), "").trim();
        for (int earlier = FIRST_SITE; earlier < i; earlier++) {
            String otherTitle = Core.prefs(context).getString(SiteStore.titleKey(earlier), "").trim();
            if (ident.equals(Core.ident(context, earlier)) && title.equals(otherTitle)) {
                return true;
            }
        }
        return false;
    }

    private static void recordDone(Context applicationContext, int i) {
        DoneLedger.add(applicationContext, Core.today(), Core.ident(applicationContext, i));
        CompletionHistory.record(applicationContext, i);
    }

    private static boolean isSiteIndex(Context context, int i) {
        return i >= FIRST_SITE && i <= SiteRoster.count(context);
    }
}
