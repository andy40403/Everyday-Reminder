package com.everyday.reminder;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Menu;
import android.view.MenuItem;

/** Syncs the checked and visible state of the options menu items with the saved preferences. */
final class MenuCheckStates {
    private static final int RENOTIFY_MIN_SDK = 34;
    private static final boolean DEFAULT_ON = true;

    private MenuCheckStates() {
    }

    static void checkCreateItems(Context context, Menu menu) {
        MenuItem showPackage = menu.findItem(R.id.menu_show_pkg);
        if (showPackage != null) {
            showPackage.setChecked(Core.prefs(context).getBoolean(Prefs.SHOW_PKG, DEFAULT_ON));
        }
    }

    static void checkPrepareItems(Context context, Menu menu) {
        MenuItem renotify = menu.findItem(R.id.menu_renotify);
        if (renotify != null) {
            renotify.setVisible(Build.VERSION.SDK_INT >= RENOTIFY_MIN_SDK);
            renotify.setChecked(Core.renotifyOn(context));
        }
    }

    static void applyCloseTitle(Menu menu) {
        MenuItem close = menu.findItem(R.id.menu_close);
        if (close != null) {
            SpannableString title = new SpannableString(EverydayApp.s(R.string.str_log_pause_off));
            title.setSpan(new ForegroundColorSpan(Palette.ALERT), 0, title.length(), 0);
            title.setSpan(new StyleSpan(Typeface.BOLD), 0, title.length(), 0);
            close.setTitle(title);
        }
    }
}
