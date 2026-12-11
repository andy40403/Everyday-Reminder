package com.everyday.reminder;

import android.widget.Toast;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;

final class SiteLauncher {
    static final String VIA_PACKAGE = "mark.via.gp";
    private static final Pattern HAS_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.\\-]*://.*");

    private SiteLauncher() {
    }

    static void openTarget(Context context, int i) {
        Context applicationContext = context.getApplicationContext();
        String trim = Core.prefs(applicationContext).getString(SiteStore.urlKey(i), "").trim();
        if (!Core.isApp(applicationContext, i)) {
            openUrl(applicationContext, trim);
            return;
        }
        try {
            Intent launchIntentForPackage = applicationContext.getPackageManager().getLaunchIntentForPackage(trim);
            if (launchIntentForPackage == null) {
                Feedback.toast(applicationContext, EverydayApp.s(R.string.str_11), Toast.LENGTH_LONG);
            } else {
                applicationContext.startActivity(launchIntentForPackage.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        } catch (Exception e) {
            Feedback.toast(applicationContext, EverydayApp.s(R.string.str_11), Toast.LENGTH_LONG);
        }
    }

    static void openUrl(Context context, String str) {
        if (str.isEmpty()) {
            Feedback.toast(context, EverydayApp.s(R.string.str_18), Toast.LENGTH_LONG);
            return;
        }
        if (!HAS_SCHEME.matcher(str).matches()) {
            str = "https://" + str;
        }
        Intent addFlags = new Intent("android.intent.action.VIEW", Uri.parse(str)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String string = Core.prefs(context).getString(Prefs.BROWSER, "");
        if (!string.isEmpty() && !BrowserResolver.SYSTEM_CHOICE.equals(string)) {
            try {
                context.startActivity(new Intent(addFlags).setPackage(string));
                return;
            } catch (Exception e) {
            }
        }
        try {
            context.startActivity(addFlags);
        } catch (Exception e3) {
            Feedback.toast(context, EverydayApp.s(R.string.str_19), Toast.LENGTH_LONG);
        }
    }

    static List<ResolveInfo> browserList(Context context) {
        List<ResolveInfo> queryIntentActivities = context.getPackageManager().queryIntentActivities(new Intent("android.intent.action.VIEW", Uri.parse("https://example.com")).addCategory("android.intent.category.BROWSABLE"), PackageManager.MATCH_ALL);
        ArrayList arrayList = new ArrayList();
        HashSet hashSet = new HashSet();
        for (ResolveInfo resolveInfo : queryIntentActivities) {
            String str = resolveInfo.activityInfo.packageName;
            if (!str.equals(context.getPackageName()) && hashSet.add(str)) {
                arrayList.add(resolveInfo);
            }
        }
        return arrayList;
    }
}
