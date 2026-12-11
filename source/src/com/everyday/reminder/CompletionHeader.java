package com.everyday.reminder;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Title row of the completion record window: title, eye and download icons, folded into the overflow icon when tight. */
final class CompletionHeader {
    private static final float TITLE_SIZE_SP = 22.0f;
    private static final float ICON_DP = 44.0f;
    private static final float ICON_PAD_DP = 6.0f;
    private static final float PAD_TOP_DP = 16.0f;
    private static final float PAD_BOTTOM_DP = 8.0f;
    private static final float DISABLED_ALPHA = 0.4f;
    private static final int ICON_SLOTS = 2;

    final LinearLayout row;
    final TextView title;
    final ImageView eyeIcon;
    final ImageView downloadIcon;
    final ImageView overflowIcon;
    private final int iconSize;

    CompletionHeader(Activity activity, int textColor, float density, int side) {
        this.iconSize = Px.of(ICON_DP, density);
        int iconPad = Px.of(ICON_PAD_DP, density);
        this.row = new LinearLayout(activity);
        this.row.setOrientation(LinearLayout.HORIZONTAL);
        this.row.setGravity(Gravity.CENTER_VERTICAL);
        this.row.setPadding(side, Px.of(PAD_TOP_DP, density), side, Px.of(PAD_BOTTOM_DP, density));
        this.title = new TextView(activity);
        this.title.setText(EverydayApp.s(R.string.str_completion_title));
        this.title.setTextSize(TITLE_SIZE_SP);
        this.title.setTextColor(textColor);
        this.title.setTypeface(null, Typeface.BOLD);
        this.row.addView(this.title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        this.eyeIcon = iconFor(activity, R.drawable.ic_completion_eye, textColor, iconPad, R.string.str_completion_view_mode);
        this.row.addView(this.eyeIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
        this.downloadIcon = iconFor(activity, R.drawable.ic_completion_download, textColor, iconPad, R.string.str_completion_download);
        this.row.addView(this.downloadIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
        this.overflowIcon = LogOverflowMenu.createIcon(activity, textColor, this.iconSize);
        this.row.addView(this.overflowIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
    }

    void foldIfTight(Activity activity, int side) {
        int available = DialogStyle.fittedWidth(activity) - 2 * side - ICON_SLOTS * this.iconSize;
        if (this.title.getPaint().measureText(this.title.getText().toString()) <= available) {
            return;
        }
        this.eyeIcon.setVisibility(View.GONE);
        this.downloadIcon.setVisibility(View.GONE);
        this.overflowIcon.setVisibility(View.VISIBLE);
    }

    void refreshDownload(ViewMode mode) {
        boolean enabled = mode.downloadable();
        this.downloadIcon.setEnabled(enabled);
        this.downloadIcon.setAlpha(enabled ? 1f : DISABLED_ALPHA);
    }

    private static ImageView iconFor(Activity activity, int drawable, int color, int padding, int tipRes) {
        ImageView icon = new ImageView(activity);
        icon.setImageResource(drawable);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        icon.setPadding(padding, padding, padding, padding);
        TooltipHint.attach(icon, EverydayApp.s(tipRes));
        return icon;
    }
}
