package com.everyday.reminder;

import android.animation.ValueAnimator;
import android.content.Context;

final class Motion {
    static final String SYSTEM = "system";
    static final String OFF = "off";
    static final String ON = "on";

    private Motion() {
    }

    static long duration(Context context, long baseMs) {
        return Math.round(baseMs * scale(context));
    }

    static float scale(Context context) {
        String setting = Core.prefs(context).getString(Prefs.ANIMATION, SYSTEM);
        if (OFF.equals(setting)) {
            return 0f;
        }
        if (ON.equals(setting)) {
            return 1f;
        }
        return ValueAnimator.getDurationScale();
    }
}
