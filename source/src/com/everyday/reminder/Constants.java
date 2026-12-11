package com.everyday.reminder;

import android.app.PendingIntent;

final class Constants {
    static final int PI_FLAGS = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
    static final int FAVICON_CONNECT_TIMEOUT_MS = 6000;
    static final int FAVICON_READ_TIMEOUT_MS = 6000;
    static final int HTTP_STATUS_OK = 200;
    static final long FALLBACK_SHOW_MS = 3000;
    static final long SIM_HOME_DELAY_MS = 350;

    private Constants() {
    }
}
