package com.everyday.reminder;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

/** 「更多功能」與其子視窗共用的按鈕、圖示與分隔線工廠。 */
final class MoreFeaturesButtons {
    static final float ICON_SIZE_DP = 26.0f;
    static final float ICON_GAP_DP = 8.0f;
    static final float STROKE_DP = 1.5f;
    static final float BUTTON_PAD_SIDE_DP = 16.0f;
    static final float BUTTON_PAD_VERTICAL_DP = 6.0f;

    private MoreFeaturesButtons() {
    }

    static void applyCenteredIcon(Activity activity, Button button, int iconRes, int textColor, float density) {
        android.graphics.drawable.Drawable icon = activity.getDrawable(iconRes);
        icon.setTint(textColor);
        android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[] {button.getBackground(), icon});
        int size = Px.of(ICON_SIZE_DP, density);
        layers.setLayerGravity(1, android.view.Gravity.CENTER);
        layers.setLayerSize(1, size, size);
        button.setBackground(layers);
    }

    static void applyIcon(Activity activity, Button button, int iconRes, int textColor, float density) {
        android.graphics.drawable.Drawable icon = activity.getDrawable(iconRes);
        int size = Px.of(ICON_SIZE_DP, density);
        icon.setBounds(0, 0, size, size);
        icon.setTint(textColor);
        button.setCompoundDrawables(icon, null, null, null);
        button.setCompoundDrawablePadding(Px.of(ICON_GAP_DP, density));
    }

    static void applyBrandIcon(Activity activity, Button button, int iconRes, float density) {
        android.graphics.drawable.Drawable icon = activity.getDrawable(iconRes);
        int size = Px.of(ICON_SIZE_DP, density);
        icon.setBounds(0, 0, size, size);
        button.setCompoundDrawables(icon, null, null, null);
        button.setCompoundDrawablePadding(Px.of(ICON_GAP_DP, density));
    }

    static View divider(Activity activity, float density) {
        View view = new View(activity);
        view.setBackgroundColor(Palette.GREY);
        return view;
    }

    static LinearLayout.LayoutParams dividerLayout(float density) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density)));
        layoutParams.topMargin = Px.of(MoreFeaturesDialog.GAP_BUTTON_TOP_DP, density);
        layoutParams.bottomMargin = 0;
        return layoutParams;
    }

    static Button bordered(Activity activity, String text, int color, float density) {
        Button button = new Button(activity);
        button.setText(text);
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setTextColor(color);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0);
        background.setCornerRadius(CornerChoice.radiusPx(activity));
        background.setStroke(Px.of(STROKE_DP, density), color);
        button.setBackground(background);
        int padSide = Px.of(BUTTON_PAD_SIDE_DP, density);
        int padVertical = Px.of(BUTTON_PAD_VERTICAL_DP, density);
        button.setPadding(padSide, padVertical, padSide, padVertical);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        return button;
    }
}
