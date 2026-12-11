package com.everyday.reminder;

import android.content.Context;
import android.widget.Toast;

final class DuplicateTargets {
    private static final String LIST_SEPARATOR = "、";

    private DuplicateTargets() {
    }

    static void warn(Context context, int site) {
        String others = listOtherSites(context, site);
        if (!others.isEmpty()) {
            Feedback.toast(context, EverydayApp.s(R.string.str_dup_target, others), Toast.LENGTH_SHORT);
        }
    }

    static boolean appOnOtherSite(Context context, int site, String packageName) {
        int count = SiteRoster.count(context);
        for (int other = 1; other <= count; other++) {
            if (other != site && Core.isApp(context, other)
                    && packageName.equals(Core.prefs(context).getString(SiteStore.urlKey(other), ""))) {
                return true;
            }
        }
        return false;
    }

    static boolean hasDuplicate(Context context, int site) {
        return !listOtherSites(context, site).isEmpty();
    }

    private static String listOtherSites(Context context, int site) {
        String ident = Core.ident(context, site);
        if (!DoneLedger.hasTarget(ident)) {
            return "";
        }
        StringBuilder list = new StringBuilder();
        int count = SiteRoster.count(context);
        for (int other = 1; other <= count; other++) {
            if (other != site && ident.equals(Core.ident(context, other))) {
                if (list.length() > 0) {
                    list.append(LIST_SEPARATOR);
                }
                list.append(other);
            }
        }
        return list.toString();
    }
}
