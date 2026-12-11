package com.everyday.reminder;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;

final class BrowserResolver {
    static final String SYSTEM_CHOICE = "system";
    private BrowserResolver() {
    }

    static Drawable systemDefaultIcon(Context context) {
        Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"));
        PackageManager packages = context.getPackageManager();
        ResolveInfo info = packages.resolveActivity(probe, PackageManager.MATCH_DEFAULT_ONLY);
        if (info == null) {
            return null;
        }
        return info.loadIcon(packages);
    }
}
