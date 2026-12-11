package com.everyday.reminder;

import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.ImageView;

/** Reads installed application icons for package-based site entries. */
final class AppIcons {
    private AppIcons() {
    }

    static boolean hasIcon(PackageManager packages, String packageName) {
        try {
            packages.getApplicationIcon(packageName);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static void paint(ImageView view, PackageManager packages, String packageName) {
        try {
            Drawable icon = packages.getApplicationIcon(packageName);
            view.clearColorFilter();
            IconFrame.raiseBorder(view);
            view.setImageDrawable(icon);
        } catch (PackageManager.NameNotFoundException e) {
            return;
        }
    }
}
