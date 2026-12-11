package com.everyday.reminder;

import android.content.Context;

enum ThemeChoice {
    SYSTEM("system", R.string.str_theme_system) {
        @Override
        boolean isDark(Context context) {
            return ThemeController.systemIsDark(context);
        }
    },
    LIGHT("light", R.string.str_theme_light) {
        @Override
        boolean isDark(Context context) {
            return false;
        }
    },
    DARK("dark", R.string.str_theme_dark) {
        @Override
        boolean isDark(Context context) {
            return true;
        }
    },
    BLACK("black", R.string.str_theme_black) {
        @Override
        boolean isDark(Context context) {
            return true;
        }
    };

    private final String storedName;
    private final int labelRes;

    ThemeChoice(String storedName, int labelRes) {
        this.storedName = storedName;
        this.labelRes = labelRes;
    }

    String storedName() {
        return storedName;
    }

    int labelRes() {
        return labelRes;
    }

    abstract boolean isDark(Context context);

    static ThemeChoice fromStored(String stored) {
        for (ThemeChoice choice : values()) {
            if (choice.storedName.equals(stored)) {
                return choice;
            }
        }
        return SYSTEM;
    }
}
