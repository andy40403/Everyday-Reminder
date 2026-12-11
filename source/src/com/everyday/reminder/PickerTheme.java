package com.everyday.reminder;

import android.app.Activity;

/** Read-only snapshot of the picker dialog's colors and density-based metrics. */
final class PickerTheme {
    private static final int LIGHT_INK = -16777216;
    private static final int DARK_INK = -2039584;
    private static final int PURE_BLACK_ICON = 0xFFFFFFFF;
    private static final int LIGHT_TRACK = -2501960;
    private static final int DARK_TRACK = -12961222;
    private static final int FOOTER_UNCHECKED = -7697782;
    private static final float PADDING_DP = 16.0f;

    private static final int RGB_MASK = 0x00FFFFFF;
    private static final int HINT_ALPHA = 0x99000000;
    final int background;
    final int ink;
    final int iconInk;
    final int hint;
    final int track;
    final int footerUnchecked;
    final float density;
    final int pad;

    private PickerTheme(boolean dark, int darkBackground, float density) {
        this.background = dark ? darkBackground : Palette.LIGHT_DIALOG_BG;
        this.ink = dark ? DARK_INK : LIGHT_INK;
        this.iconInk = dark && darkBackground == Palette.PURE_BLACK ? PURE_BLACK_ICON : this.ink;
        this.hint = (this.ink & RGB_MASK) | HINT_ALPHA;
        this.track = dark ? DARK_TRACK : LIGHT_TRACK;
        this.footerUnchecked = FOOTER_UNCHECKED;
        this.density = density;
        this.pad = Px.of(PADDING_DP, density);
    }

    static PickerTheme load(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        return new PickerTheme(ThemeController.isDark(activity), ThemeController.darkBackground(activity), density);
    }
}
