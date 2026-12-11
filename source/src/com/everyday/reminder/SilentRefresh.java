package com.everyday.reminder;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Silent background checks run on each return to the foreground: at most once per interval, only when online. */
final class SilentRefresh {
    static final String KEY_APPS = "apps";
    static final String KEY_FAVICONS = "favicons";
    static final String KEY_BROWSERS = "browsers";
    private static final long INTERVAL_MS = 4L * 60L * 60L * 1000L;
    private static final String KEY_PREFIX = "silent_refresh_";
    private static final String THREAD_NAME = "silent-refresh";

    private SilentRefresh() {
    }

    static void onForeground(MainActivity activity) {
        if (!online(activity)) {
            return;
        }
        if (isDue(activity, KEY_FAVICONS)) {
            stamp(activity, KEY_FAVICONS);
            SiteIcons.recheckAllSilently(activity);
        }
        if (isDue(activity, KEY_BROWSERS)) {
            stamp(activity, KEY_BROWSERS);
            activity.browsers.refreshIfChanged(activity);
        }
        if (isDue(activity, KEY_APPS)) {
            stamp(activity, KEY_APPS);
            final Context app = activity.getApplicationContext();
            Workers.dedicated(new Runnable() {
                @Override
                public void run() {
                    if (appListChanged(app)) {
                        AppCache.rebuild(app);
                    }
                }
            }, THREAD_NAME);
        }
    }

    static boolean isDue(Context context, String key) {
        long last = Core.prefs(context).getLong(KEY_PREFIX + key, 0L);
        return System.currentTimeMillis() - last >= INTERVAL_MS;
    }

    private static void stamp(Context context, String key) {
        Core.prefs(context).edit().putLong(KEY_PREFIX + key, System.currentTimeMillis()).apply();
    }

    static boolean online(Context context) {
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) {
            return false;
        }
        NetworkInfo info = manager.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    private static boolean appListChanged(Context context) {
        List<String[]> rows = AppCache.read(context);
        if (rows == null) {
            return true;
        }
        Set<String> cached = new HashSet<String>();
        for (String[] row : rows) {
            cached.add(row[0]);
        }
        Set<String> installed = LauncherApps.userPackages(context.getPackageManager());
        return !installed.equals(cached);
    }
}
