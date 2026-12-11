package com.everyday.reminder;

import android.content.Context;

/** Answers questions about the site addresses as a whole. */
final class SiteUrls {
    private static final int FIRST_SITE = 1;

    private SiteUrls() {
    }

    static boolean anyUrlSet(Context context) {
        for (int site = FIRST_SITE; site <= SiteRoster.count(context); site++) {
            if (!Core.prefs(context).getString(SiteStore.urlKey(site), "").trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
