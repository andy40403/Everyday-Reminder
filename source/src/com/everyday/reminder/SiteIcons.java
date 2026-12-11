package com.everyday.reminder;

import android.widget.ImageView;

final class SiteIcons {
    private SiteIcons() {
    }

    static void refreshIconsForced(MainActivity activity) {
        activity.siteTally.begin();
        for (int site = 1; site <= SiteRoster.count(activity); site++) {
            SiteIcons.forceRefreshSite(activity, site);
        }
    }

    static void refreshMissingOnForeground(MainActivity activity) {
        int missing = 0;
        for (int site = 1; site <= SiteRoster.count(activity); site++) {
            if (iconMissing(activity, site)) {
                missing++;
            }
        }
        if (missing == 0) {
            return;
        }
        activity.siteTally.begin(missing);
        for (int site = 1; site <= SiteRoster.count(activity); site++) {
            if (iconMissing(activity, site)) {
                forceRefreshSite(activity, site);
            }
        }
    }

    static boolean iconMissing(MainActivity activity, int site) {
        if (Core.isApp(activity, site)) {
            return false;
        }
        String url = urlText(activity, site).trim();
        if (url.isEmpty()) {
            return false;
        }
        String host = Favicon.hostFor(url);
        return host != null && !FaviconCache.pngFile(activity, host).exists();
    }

    static void recheckAllSilently(MainActivity activity) {
        for (int site = 1; site <= SiteRoster.count(activity); site++) {
            if (!Core.isApp(activity, site) && !urlText(activity, site).trim().isEmpty()) {
                forceRefreshSite(activity, site);
            }
        }
    }

    static void refreshEmptyIcons(MainActivity activity) {
        for (int site = 1; site <= SiteRoster.count(activity); site++) {
            if (siteIcon(activity, site).getDrawable() == null) {
                SiteIcons.forceRefreshSite(activity, site);
            }
        }
    }

    static void refreshIconsIfChanged(MainActivity activity) {
        for (int site = 1; site <= SiteRoster.count(activity); site++) {
            SiteIcons.refreshSiteIfChanged(activity, site);
        }
    }

    static void refreshSiteIfChanged(MainActivity activity, int i) {
        String key = SiteKeys.snapshotKey(activity, i, SiteIcons.urlText(activity, i));
        if (key.equals(activity.siteRows.shownKey(i))) {
            return;
        }
        activity.siteRows.setShownKey(i, key);
        if (Core.isApp(activity, i)) {
            SiteIconUpdate.showAppIcon(activity, SiteIcons.siteIcon(activity, i), SiteKeys.appPackage(activity, i));
        } else {
            SiteIconUpdate.forChanged(activity, SiteIcons.siteIcon(activity, i), SiteIcons.urlText(activity, i));
        }
    }

    static void forceRefreshSite(MainActivity activity, int i) {
        activity.siteRows.setShownKey(i, SiteKeys.snapshotKey(activity, i, SiteIcons.urlText(activity, i)));
        if (Core.isApp(activity, i)) {
            String packageName = SiteKeys.appPackage(activity, i);
            SiteIconUpdate.showAppIcon(activity, SiteIcons.siteIcon(activity, i), packageName);
            activity.siteTally.record(AppIcons.hasIcon(activity.getPackageManager(), packageName));
        } else {
            SiteIconUpdate.forRefresh(activity, SiteIcons.siteIcon(activity, i), SiteIcons.urlText(activity, i));
        }
    }

    static String urlText(MainActivity activity, int i) {
        return activity.siteRows.get(i - 1).url.getText().toString();
    }

    static ImageView siteIcon(MainActivity activity, int i) {
        return activity.siteRows.get(i - 1).favicon;
    }
}
