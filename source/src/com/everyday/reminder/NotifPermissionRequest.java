package com.everyday.reminder;

import android.os.Build;

/** Requests the notification permission on Android 13 and later, and opens the app's notification settings on earlier versions. */
final class NotifPermissionRequest {
    static final int REQUEST_CODE = 1001;
    private static final int PERMISSION_SDK = 33;
    private static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";

    private NotifPermissionRequest() {
    }

    static void request(MainActivity activity) {
        if (Build.VERSION.SDK_INT >= PERMISSION_SDK) {
            activity.requestPermissions(new String[]{POST_NOTIFICATIONS}, REQUEST_CODE);
        } else {
            NotifSettings.open(activity);
        }
    }
}
