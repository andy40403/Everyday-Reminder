package com.everyday.reminder;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Loads the installed browsers as menu entries, sorted by their label. */
final class BrowserCatalog {
    private BrowserCatalog() {
    }

    static List<MainActivity.BrowserEntry> load(Context context) {
        PackageManager packageManager = context.getPackageManager();
        List<MainActivity.BrowserEntry> entries = new ArrayList<>();
        for (ResolveInfo resolveInfo : SiteLauncher.browserList(context)) {
            String packageName = resolveInfo.activityInfo.packageName;
            String label = resolveInfo.loadLabel(packageManager).toString();
            entries.add(new MainActivity.BrowserEntry(packageName, label,
                    BrowserIcons.normalized(context, resolveInfo, packageManager)));
        }
        Collections.sort(entries, new Comparator<MainActivity.BrowserEntry>() {
            @Override
            public int compare(MainActivity.BrowserEntry first, MainActivity.BrowserEntry second) {
                return first.label.compareToIgnoreCase(second.label);
            }
        });
        return entries;
    }
}
