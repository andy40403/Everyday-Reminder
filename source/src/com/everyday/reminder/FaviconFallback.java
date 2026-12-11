package com.everyday.reminder;

import android.content.Context;
import android.graphics.PorterDuff;
import android.widget.ImageView;

/** Shows the placeholder icon for a site, tinted with a status color that adapts to dark mode. */
final class FaviconFallback {
    private FaviconFallback() {
    }

    static void show(Context context, ImageView view, int colorRes) {
        view.setImageResource(R.drawable.ic_stat_everyday);
        int tint = colorRes == R.color.ink && ThemeController.isDark(context) ? R.color.dark_text : colorRes;
        view.setColorFilter(context.getResources().getColor(tint), PorterDuff.Mode.SRC_IN);
    }
}
