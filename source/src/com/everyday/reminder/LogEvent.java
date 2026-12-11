package com.everyday.reminder;

enum LogEvent {
    INSTALL(R.string.str_12, 0),
    UPDATE(R.string.str_log_update_prefix, 0),
    NOTIFY_DONE(R.string.str_log_notify_done, 0),
    OPEN_DONE(R.string.str_16, 0),
    EDIT_DONE(R.string.str_log_edit_done, 0),
    EDIT_CANCEL(R.string.str_log_edit_cancel, 0),
    PAUSE_ON(R.string.str_log_pause_on, 0),
    PAUSE_OFF(R.string.str_log_pause_off, 0),
    DISMISS_RENOTIFY(R.string.str_01, R.string.str_02),
    DISMISS_SILENT(R.string.str_03, R.string.str_04),
    MIDNIGHT_EXACT(R.string.str_23, 0),
    MIDNIGHT_OTHER(R.string.str_24, 0);

    private final int prefixRes;
    private final int suffixRes;

    LogEvent(int prefixRes, int suffixRes) {
        this.prefixRes = prefixRes;
        this.suffixRes = suffixRes;
    }

    String render(String argument) {
        String text = EverydayApp.s(prefixRes) + argument;
        return suffixRes == 0 ? text : text + EverydayApp.s(suffixRes);
    }

    static LogEvent fromKey(String key) {
        LogEvent[] all = values();
        for (int index = 0; index < all.length; index++) {
            if (all[index].name().equals(key)) {
                return all[index];
            }
        }
        return null;
    }
}
