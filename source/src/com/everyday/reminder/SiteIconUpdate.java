package com.everyday.reminder;

import android.graphics.Bitmap;
import android.widget.ImageView;

/** Loads the icon of one site: a cached or freshly fetched favicon for an address, or the installed app icon for a package. */
final class SiteIconUpdate {
    private SiteIconUpdate() {
    }

    static void forChanged(MainActivity activity, ImageView view, String url) {
        if (isBlank(url)) {
            FaviconFallback.show(activity, view, R.color.hint);
            return;
        }
        String host = Favicon.hostFor(url);
        if (host == null) {
            FaviconFallback.show(activity, view, R.color.favicon_fail);
            return;
        }
        Bitmap cached = FaviconCache.loadCached(activity, host);
        if (cached != null) {
            FaviconSeed.paintCached(view, cached);
            return;
        }
        FaviconFallback.show(activity, view, FaviconSeed.placeholderColor(activity, host));
        if (FaviconCache.recentlyFailed(activity, host)) {
            return;
        }
        Favicon.fetch(activity, host, new FaviconCallback(activity, view, null));
    }

    static void forRefresh(MainActivity activity, ImageView view, String url) {
        if (isBlank(url)) {
            FaviconFallback.show(activity, view, R.color.hint);
            return;
        }
        String host = Favicon.hostFor(url);
        if (host == null) {
            activity.siteTally.record(false);
            FaviconFallback.show(activity, view, R.color.favicon_fail);
            return;
        }
        Bitmap cached = FaviconCache.loadCached(activity, host);
        FaviconFallback.show(activity, view, R.color.ink);
        Favicon.fetch(activity, host, new TallyingFaviconCallback(activity, new FaviconCallback(activity, view, cached)));
    }

    static void showAppIcon(MainActivity activity, ImageView view, String packageName) {
        if (AppIcons.hasIcon(activity.getPackageManager(), packageName)) {
            AppIcons.paint(view, activity.getPackageManager(), packageName);
        } else {
            FaviconFallback.show(activity, view, R.color.favicon_fail);
        }
    }

    private static boolean isBlank(String url) {
        return url == null || url.trim().isEmpty();
    }
}
