package com.everyday.reminder;

import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Hint shown when the download is pressed: a title and one close button. */
final class CompletionHintDialog {
    private static final float PAD_DP = 24.0f;
    private static final float TITLE_SIZE_SP = 22.0f;
    private static final float GAP_DP = 16.0f;
    private static final float HINT_TOP_RATIO = 0.18f;

    private CompletionHintDialog() {
    }

    static void show(final MainActivity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        boolean dark = ThemeController.isDark(activity);
        final int ink = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        int pad = Px.of(PAD_DP, density);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        TextView title = new TextView(activity);
        title.setText(EverydayApp.s(R.string.str_completion_hint_title));
        title.setTextSize(TITLE_SIZE_SP);
        title.setTextColor(ink);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final Dialog dialog = DialogStyle.newPageDialog(activity, root);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        Button close = MoreFeaturesButtons.bordered(activity, EverydayApp.s(R.string.str_44), ink, density);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams closeLayout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeLayout.topMargin = Px.of(GAP_DP, density);
        closeLayout.gravity = Gravity.END;
        root.addView(close, closeLayout);
        Window window = dialog.getWindow();
        window.setLayout(DialogStyle.fittedWidth(activity), ViewGroup.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.TOP);
        android.view.WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.y = Math.round(activity.getResources().getDisplayMetrics().heightPixels * HINT_TOP_RATIO);
        window.setAttributes(attributes);
        GradientDrawable surface = DialogStyle.roundedSurface(activity,
                dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG);
        window.setBackgroundDrawable(surface);
        window.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        dialog.show();
    }
}
