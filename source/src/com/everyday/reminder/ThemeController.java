package com.everyday.reminder;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.view.View;

/** Owns the app's dark-mode preference, switching it, and the system menu and handle styles that follow it. */
final class ThemeController {
    private ThemeController() {
    }

    static void applyDarkMenuStyle(Activity activity) {
        int menuStyle = currentChoice(activity) == ThemeChoice.BLACK ? R.style.MenuBlack : R.style.MenuDark;
        activity.getTheme().applyStyle(menuStyle, true);
        activity.getTheme().applyStyle(R.style.HandleDark, true);
    }

    static void applyLightMenuStyle(Activity activity) {
        activity.getTheme().applyStyle(R.style.MenuLight, true);
        activity.getTheme().applyStyle(R.style.HandleLight, true);
    }

    static boolean isDark(Context context) {
        return currentChoice(context).isDark(context);
    }

    static boolean systemIsDark(Context context) {
        int uiMode = context.getResources().getConfiguration().uiMode;
        return (uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static ThemeChoice currentChoice(Context context) {
        SharedPreferences prefs = Core.prefs(context);
        if (!prefs.contains(Prefs.APP_THEME)) {
            return legacyChoice(prefs);
        }
        return ThemeChoice.fromStored(prefs.getString(Prefs.APP_THEME, ""));
    }

    private static ThemeChoice legacyChoice(SharedPreferences prefs) {
        if (!prefs.contains(Prefs.DARK)) {
            return ThemeChoice.SYSTEM;
        }
        return prefs.getBoolean(Prefs.DARK, false) ? ThemeChoice.DARK : ThemeChoice.LIGHT;
    }

    static int darkBackground(Context context) {
        return currentChoice(context) == ThemeChoice.BLACK ? Palette.PURE_BLACK : Palette.DARK_BG;
    }

    static void choose(MainActivity activity, ThemeChoice choice) {
        boolean wasDark = isDark(activity);
        Core.prefs(activity).edit().putString(Prefs.APP_THEME, choice.storedName()).apply();
        boolean nowDark = isDark(activity);
        if (!wasDark && nowDark) {
            ThemeAnimator.animateToDark(activity);
        } else if (wasDark && !nowDark) {
            ThemeAnimator.animateToLight(activity);
        } else {
            applyStored(activity);
        }
        paintTaskDescription(activity);
        refreshMoreFeatures(activity);
    }

    static void paintTaskDescription(MainActivity activity) {
        int color = isDark(activity) ? darkBackground(activity) : Palette.LIGHT_BG;
        activity.setTaskDescription(new android.app.ActivityManager.TaskDescription(
                EverydayApp.s(R.string.app_name), null, color));
    }

    static void paintLaunchBackground(Activity activity, View scroll) {
        if (!isDark(activity)) {
            return;
        }
        int color = darkBackground(activity);
        activity.getWindow().setBackgroundDrawable(new ColorDrawable(color));
        scroll.setBackgroundColor(color);
    }

    static void applyStored(MainActivity activity) {
        paintTaskDescription(activity);
        if (isDark(activity)) {
            applyDark(activity);
        } else {
            applyLight(activity);
        }
    }

    private static void applyDark(MainActivity activity) {
        activity.getTheme().applyStyle(R.style.HandleDark, true);
        applyDarkMenuStyle(activity);
        int darkBackground = darkBackground(activity);
        ThemePainter.paintTheme(activity, darkBackground, Palette.DARK_TEXT, ThemeTone.DARK);
        CompletionButton.repaint(activity);
    }

    private static void applyLight(MainActivity activity) {
        activity.getTheme().applyStyle(R.style.HandleLight, true);
        applyLightMenuStyle(activity);
        ThemePainter.paintTheme(activity, Palette.LIGHT_BG, Palette.LIGHT_TEXT, ThemeTone.LIGHT);
        CompletionButton.repaint(activity);
    }

    static void refreshMoreFeatures(MainActivity activity) {
        activity.invalidateOptionsMenu();
        BottomBar.repaintAddRow(activity);
        if (activity.openMoreFeatures != null) {
            MoreFeaturesTheme.rebuild(activity, activity.openMoreFeatures);
        }
    }
}
