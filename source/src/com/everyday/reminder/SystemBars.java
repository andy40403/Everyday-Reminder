package com.everyday.reminder;

import android.app.Activity;
import android.os.Build;
import android.view.View;

/** Paints the status and navigation bars, and switches their icons between light and dark appearance. */
final class SystemBars {
    private static final int EDGE_TO_EDGE_SDK = 35;
    private static final int FORCE_DARK_SDK = 29;
    private static final int INSETS_CONTROLLER_SDK = 30;
    private static final int DARK_BAR_APPEARANCE = 0;
    private static final int LIGHT_BAR_APPEARANCE = 24;
    private static final int NO_APPEARANCE_RECORDED = -1;

    private int lastAppearance = NO_APPEARANCE_RECORDED;

    void paintColors(Activity activity, int color) {
        if (Build.VERSION.SDK_INT < EDGE_TO_EDGE_SDK) {
            activity.getWindow().setStatusBarColor(color);
            activity.getWindow().setNavigationBarColor(color);
        }
        if (Build.VERSION.SDK_INT >= FORCE_DARK_SDK) {
            activity.getWindow().getDecorView().setForceDarkAllowed(false);
        }
    }

    void applyDarkIcons(Activity activity) {
        if (Build.VERSION.SDK_INT >= INSETS_CONTROLLER_SDK) {
            applyAppearance(activity, DARK_BAR_APPEARANCE);
        } else {
            clearLightFlags(activity);
        }
    }

    void applyLightIcons(Activity activity) {
        if (Build.VERSION.SDK_INT >= INSETS_CONTROLLER_SDK) {
            applyAppearance(activity, LIGHT_BAR_APPEARANCE);
        } else {
            setLightFlags(activity);
        }
    }

    private void applyAppearance(Activity activity, int appearance) {
        this.lastAppearance = appearance;
        activity.getWindow().getInsetsController().setSystemBarsAppearance(appearance, LIGHT_BAR_APPEARANCE);
    }

    private static void clearLightFlags(Activity activity) {
        View decorView = activity.getWindow().getDecorView();
        int flags = decorView.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decorView.setSystemUiVisibility(flags & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    private static void setLightFlags(Activity activity) {
        View decorView = activity.getWindow().getDecorView();
        int flags = decorView.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decorView.setSystemUiVisibility(flags | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }
}
