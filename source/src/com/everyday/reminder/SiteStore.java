package com.everyday.reminder;

final class SiteStore {
    private SiteStore() {
    }

    static String urlKey(int site) {
        return "url" + site;
    }

    static String titleKey(int site) {
        return "title" + site;
    }

    static String doneKey(int site) {
        return "done" + site;
    }

    static String appKey(int site) {
        return "app" + site;
    }

    static String notifyKey(int site) {
        return "notify" + site;
    }

    static boolean notifyOn(android.content.Context context, int site) {
        return Core.prefs(context).getBoolean(notifyKey(site), true);
    }

    static String groupKey(int site) {
        return "everyday_group_site" + site;
    }

    static boolean isApp(android.content.Context context, int site) {
        return Prefs.of(context).getBoolean(appKey(site), false);
    }
}
