package com.everyday.reminder;

import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

/** Answers whether the app's notifications are blocked, which matters only when reminders are not paused. */
final class NotifPermission {
    private static final String NOTIFICATION_SERVICE = "notification";

    private NotifPermission() {
    }

    static boolean isBlocked(Context context) {
        NotificationManager manager = (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
        return !(manager.areNotificationsEnabled() || Core.isPaused(context));
    }

    static boolean canRequest(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !Core.prefs(context).getBoolean(Prefs.NOTIF_PERMANENTLY_DENIED, false);
    }

    static void recordDenial(MainActivity activity) {
        boolean stillBlocked = isBlocked(activity);
        boolean canAskAgain = activity.shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS);
        if (stillBlocked && !canAskAgain) {
            Core.prefs(activity).edit().putBoolean(Prefs.NOTIF_PERMANENTLY_DENIED, true).apply();
        }
    }
}
