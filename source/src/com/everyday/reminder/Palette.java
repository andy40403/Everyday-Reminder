package com.everyday.reminder;

final class Palette {
    static final int DARK_BG = -15592942;
    static final int PURE_BLACK = -16777216;
    static final int DARK_TEXT = -2039584;
    static final int LIGHT_BG = -264476;
    static final int LIGHT_DIALOG_BG = blend(LIGHT_BG, -1, 0.5f);
    static final int DARK_DIALOG_BG = blend(-15592942, -1, 0.12f);
    static final int LIGHT_TEXT = -16777216;
    static final int STROKE_DARK = -4868683;
    static final int STROKE_LIGHT = -3552823;
    static final int GREY = -6381922;
    static final int ALERT = -1754827;
    static final int LINK_LIGHT = -15906911;
    static final int LINK_DARK = -10177034;
    static final int POSITIVE_DARK = -12345273;

    private Palette() {
    }

    static int blend(int from, int to, float fraction) {
        int alpha = Math.round(android.graphics.Color.alpha(from) + (android.graphics.Color.alpha(to) - android.graphics.Color.alpha(from)) * fraction);
        int red = Math.round(android.graphics.Color.red(from) + (android.graphics.Color.red(to) - android.graphics.Color.red(from)) * fraction);
        int green = Math.round(android.graphics.Color.green(from) + (android.graphics.Color.green(to) - android.graphics.Color.green(from)) * fraction);
        int blue = Math.round(android.graphics.Color.blue(from) + (android.graphics.Color.blue(to) - android.graphics.Color.blue(from)) * fraction);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }
}
