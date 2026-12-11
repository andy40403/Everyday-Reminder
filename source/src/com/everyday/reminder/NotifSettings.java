package com.everyday.reminder;

import android.content.Context;
import android.content.Intent;

/** Opens the system notification settings page for this app. */
final class NotifSettings {
    private static final String ACTION_APP_NOTIFICATION_SETTINGS = "android.settings.APP_NOTIFICATION_SETTINGS";
    private static final String EXTRA_APP_PACKAGE = "android.provider.extra.APP_PACKAGE";

    private NotifSettings() {
    }

    static void open(Context context) {
        context.startActivity(new Intent(ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(EXTRA_APP_PACKAGE, context.getPackageName()));
    }
}
