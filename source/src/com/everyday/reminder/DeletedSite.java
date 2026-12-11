package com.everyday.reminder;

import android.content.Context;

final class DeletedSite {
    final int site;
    final String url;
    final String title;
    final boolean app;
    final boolean notify;

    private DeletedSite(int site, String url, String title, boolean app, boolean notify) {
        this.site = site;
        this.url = url;
        this.title = title;
        this.app = app;
        this.notify = notify;
    }

    static DeletedSite capture(Context context, int site) {
        return new DeletedSite(site,
                Core.prefs(context).getString(SiteStore.urlKey(site), ""),
                Core.prefs(context).getString(SiteStore.titleKey(site), ""),
                Core.prefs(context).getBoolean(SiteStore.appKey(site), false),
                SiteStore.notifyOn(context, site));
    }
}
