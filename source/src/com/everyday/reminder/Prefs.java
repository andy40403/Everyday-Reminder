package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    static final String FILE_NAME = "everyday";

    static final String BROWSER = "browser_pkg";
    static final String BROWSER_LABEL = "browser_label";
    static final String BUTTON_SP = "button_font_sp";
    static final String NOTIF_PERMANENTLY_DENIED = "notif_permanently_denied";
    static final String DARK = "dark_mode";
    static final String ENHANCED = "enhanced_mode";
    static final String LANGUAGE = "language_tag";
    static final String PAUSED = "reminders_off";
    static final String RENOTIFY = "renotify";
    static final String SHOW_PKG = "show_pkg";
    static final String LAUNCHED = "launched";
    static final String LAUNCH_COUNT = "launch_count";
    static final String LAST_SYNC_DAY = "last_sync_day";
    static final String LAST_VERSION = "last_version";
    static final String FAVICON_SCHEMA = "favicon_schema";
    static final String MIGR_DONEID = "migr_doneid";
    static final String SITE_COUNT = "site_count";
    static final String DONE_LEDGER = "done_ledger";
    static final String HISTORY_START_DAY = "history_start_day";
    static final String COMPLETION_VIEW = "completion_view_mode";
    static final String ANIMATION = "animation";
    static final String APP_THEME = "app_theme";
    static final String SOFT_LIMIT_CONFIRMED = "soft_limit_confirmed";
    static final String LOG_TEXT_LEVEL = "log_text_level";
    static final String MIDNIGHT_MODE = "midnight_mode";

    private Prefs() {
    }

    static SharedPreferences of(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE_NAME, 0);
    }
}
