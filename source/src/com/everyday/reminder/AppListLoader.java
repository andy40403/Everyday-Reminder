package com.everyday.reminder;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

final class AppListLoader {
    private static final String ACTION_MAIN = "android.intent.action.MAIN";
    private static final String CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER";
    private static final String LABEL_SEPARATOR_PKG = null;
    private static final String LABEL_SEPARATOR_TEXT = "";

    private AppListLoader() {
    }

    static List<AppPicker.Entry> load(Context context, PackageManager packageManager) {
        List<AppPicker.Entry> cached = AppPicker.CACHE == null ? null : AppPicker.CACHE.get();
        if (cached != null) {
            return cached;
        }
        if (!AppCache.exists(context)) {
            AppCache.rebuild(context);
        }
        ArrayList<AppPicker.Entry> entries = readInstalledEntries(context, packageManager);
        preloadIcons(context, packageManager, entries);
        List<AppPicker.Entry> latin = new ArrayList<>();
        List<AppPicker.Entry> others = new ArrayList<>();
        for (AppPicker.Entry entry : entries) {
            (isLatin(entry.label) ? latin : others).add(entry);
        }
        Collections.sort(others, new Comparator<AppPicker.Entry>() {
            @Override
            public int compare(AppPicker.Entry first, AppPicker.Entry second) {
                return first.label.compareTo(second.label);
            }
        });
        Collections.sort(latin, new Comparator<AppPicker.Entry>() {
            @Override
            public int compare(AppPicker.Entry first, AppPicker.Entry second) {
                return first.label.compareToIgnoreCase(second.label);
            }
        });
        entries.clear();
        entries.addAll(latin);
        if (!others.isEmpty() && !latin.isEmpty()) {
            entries.add(new AppPicker.Entry(LABEL_SEPARATOR_PKG, LABEL_SEPARATOR_TEXT));
        }
        entries.addAll(others);
        AppPicker.CACHE = new SoftReference<>(entries);
        return entries;
    }

    private static ArrayList<AppPicker.Entry> readInstalledEntries(Context context, PackageManager packageManager) {
        ArrayList<AppPicker.Entry> entries = new ArrayList<>();
        List<String[]> rows = AppCache.read(context);
        if (rows == null) {
            return entries;
        }
        Set<String> installed = installedPackages(packageManager);
        for (String[] row : rows) {
            if (!row[0].equals(context.getPackageName()) && installed.contains(row[0])) {
                entries.add(new AppPicker.Entry(row[0], row[1]));
            }
        }
        return entries;
    }

    private static void preloadIcons(Context context, PackageManager packageManager, List<AppPicker.Entry> entries) {
        for (AppPicker.Entry entry : entries) {
            if (AppPicker.ICONS.get(entry.pkg) != null) {
                continue;
            }
            Drawable icon = AppCache.loadIcon(context, packageManager, entry.pkg);
            if (icon != null) {
                AppPicker.ICONS.put(entry.pkg, AppPicker.scaledIcon(context, icon));
            }
        }
    }

    private static boolean isLatin(String label) {
        if (label == null || label.isEmpty()) {
            return false;
        }
        char first = Character.toUpperCase(label.charAt(0));
        return (first >= 'A' && first <= 'Z') || (first >= '0' && first <= '9');
    }

    private static Set<String> installedPackages(PackageManager packageManager) {
        return LauncherApps.packages(LauncherApps.query(packageManager));
    }
}
