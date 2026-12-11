package com.everyday.reminder;

import android.app.Activity;

enum ThemeTone {
    DARK(Palette.STROKE_DARK) {
        @Override
        void applyMenuStyle(Activity activity) {
            ThemeController.applyDarkMenuStyle(activity);
        }

        @Override
        void applyBarIcons(SystemBars bars, Activity activity) {
            bars.applyDarkIcons(activity);
        }
    },
    LIGHT(Palette.STROKE_LIGHT) {
        @Override
        void applyMenuStyle(Activity activity) {
            ThemeController.applyLightMenuStyle(activity);
        }

        @Override
        void applyBarIcons(SystemBars bars, Activity activity) {
            bars.applyLightIcons(activity);
        }
    };

    private final int strokeColor;

    ThemeTone(int strokeColor) {
        this.strokeColor = strokeColor;
    }

    int strokeColor() {
        return strokeColor;
    }

    abstract void applyMenuStyle(Activity activity);

    abstract void applyBarIcons(SystemBars bars, Activity activity);
}
