package com.everyday.reminder;

import android.app.Activity;

/** 「更多功能」視窗高度快取：記憶體優先，其次偏好設定；依語言、密度、字級、方向與寬度分開記錄。 */
final class MoreHeightCache {
    private static final String HEIGHT_KEY_PREFIX = "more_height_";
    private static int heightPx;

    private MoreHeightCache() {
    }

    static int read(Activity activity) {
        if (heightPx > 0) {
            return heightPx;
        }
        return Prefs.of(activity).getInt(keyFor(activity), 0);
    }

    static void remember(Activity activity, int height) {
        heightPx = height;
        Prefs.of(activity).edit().putInt(keyFor(activity), height).apply();
    }

    private static String keyFor(Activity activity) {
        android.content.res.Configuration config = activity.getResources().getConfiguration();
        return HEIGHT_KEY_PREFIX + config.getLocales().get(0).toLanguageTag() + "_"
                + activity.getResources().getDisplayMetrics().density + "_"
                + config.fontScale + "_" + config.orientation + "_"
                + DialogStyle.fittedWidth(activity);
    }
}
