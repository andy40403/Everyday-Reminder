package com.everyday.reminder;

import android.content.Context;

/** Builds the snapshot key that tells whether a site's icon needs to be refreshed, and reads a site's package name. */
final class SiteKeys {
    private static final String APP_PREFIX = "app:";
    private static final String URL_PREFIX = "url:";

    private SiteKeys() {
    }

    static String snapshotKey(Context context, int site, String urlText) {
        return Core.isApp(context, site) ? APP_PREFIX + appPackage(context, site) : URL_PREFIX + urlText;
    }

    static String appPackage(Context context, int site) {
        return Core.prefs(context).getString(SiteStore.urlKey(site), "");
    }
}
