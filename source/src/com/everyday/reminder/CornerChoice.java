package com.everyday.reminder;

import android.content.Context;
import android.graphics.Outline;
import android.view.View;
import android.view.ViewOutlineProvider;

/** App-wide corner radius level. The default is 3dp. */
enum CornerChoice {
    OFF(R.string.str_corner_off, 0f),
    DEFAULT(R.string.str_corner_default, 3f),
    NORMAL(R.string.str_corner_normal, 8f),
    STANDARD(R.string.str_corner_standard, 16f),
    STRONG(R.string.str_corner_strong, 26f);

    static final String PREF_KEY = "corner_choice";

    final int labelRes;
    final float dp;

    CornerChoice(int labelRes, float dp) {
        this.labelRes = labelRes;
        this.dp = dp;
    }

    static CornerChoice current(Context context) {
        int saved = Core.prefs(context).getInt(PREF_KEY, DEFAULT.ordinal());
        if (saved < 0 || saved >= values().length) {
            return DEFAULT;
        }
        return values()[saved];
    }

    static void choose(Context context, CornerChoice choice) {
        Core.prefs(context).edit().putInt(PREF_KEY, choice.ordinal()).apply();
    }

    static float radiusPx(Context context) {
        return current(context).dp * context.getResources().getDisplayMetrics().density;
    }


    static void clipToRadius(View view) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), radiusPx(target.getContext()));
            }
        });
    }
}
