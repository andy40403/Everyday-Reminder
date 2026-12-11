package com.everyday.reminder;

import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

final class NotifHintDialog {
    private static final float PAD_DP = 24.0f;
    private static final float GAP_DP = 12.0f;
    private static final float TITLE_SIZE_SP = 22.0f;
    private static final float BODY_SIZE_SP = 16.0f;
    private static final float HINT_TOP_RATIO = 0.18f;

    private NotifHintDialog() {
    }

    static Dialog show(MainActivity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        boolean dark = ThemeController.isDark(activity);
        int text = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        int pad = Px.of(PAD_DP, density);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(activity);
        title.setText(EverydayApp.s(R.string.str_notif_hint_title));
        title.setTextSize(TITLE_SIZE_SP);
        title.setTextColor(text);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView body = new TextView(activity);
        body.setText(EverydayApp.s(R.string.str_notif_hint_body));
        body.setTextSize(BODY_SIZE_SP);
        body.setTextColor(text);
        LinearLayout.LayoutParams bodyLayout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLayout.topMargin = Px.of(GAP_DP, density);
        root.addView(body, bodyLayout);

        Dialog dialog = DialogStyle.newPageDialog(activity, root);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        DialogStyle.moveToBackOnCancel(activity, dialog);
        Window window = dialog.getWindow();
        window.setLayout(DialogStyle.fittedWidth(activity), ViewGroup.LayoutParams.WRAP_CONTENT);
        window.setGravity(android.view.Gravity.TOP);
        android.view.WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.y = Math.round(activity.getResources().getDisplayMetrics().heightPixels * HINT_TOP_RATIO);
        window.setAttributes(attributes);
        GradientDrawable surface = DialogStyle.roundedSurface(activity, dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG);
        window.setBackgroundDrawable(surface);
        window.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        dialog.show();
        return dialog;
    }
}
