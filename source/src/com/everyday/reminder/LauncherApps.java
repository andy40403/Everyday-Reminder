package com.everyday.reminder;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** One definition of "which apps appear in the launcher", shared by the app-list cache and its refresh check. */
final class LauncherApps {
    private static final int FLAG_SYSTEM = 1;

    private LauncherApps() {
    }

    static List<ResolveInfo> query(PackageManager packageManager) {
        return packageManager.queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
    }

    /** User-installed launcher apps, one entry per package: exactly what the app-list cache stores. */
    static ArrayList<ResolveInfo> userApps(PackageManager packageManager) {
        HashSet<String> seen = new HashSet<String>();
        ArrayList<ResolveInfo> apps = new ArrayList<ResolveInfo>();
        for (ResolveInfo info : query(packageManager)) {
            boolean system = (info.activityInfo.applicationInfo.flags & FLAG_SYSTEM) != 0;
            if (seen.add(info.activityInfo.packageName) && !system) {
                apps.add(info);
            }
        }
        return apps;
    }

    static Set<String> userPackages(PackageManager packageManager) {
        return packages(userApps(packageManager));
    }

    static Set<String> packages(List<ResolveInfo> infos) {
        HashSet<String> names = new HashSet<String>();
        for (ResolveInfo info : infos) {
            names.add(info.activityInfo.packageName);
        }
        return names;
    }
}
