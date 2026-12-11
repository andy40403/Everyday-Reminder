package com.everyday.reminder;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The log dialog's title row: the title followed by the zoom, delete, copy and overflow icons. */
final class LogTitleBar {
    private static final float TITLE_SIZE_SP = 22.0f;
    private static final float DELETE_ICON_SIZE_DP = 44.0f;
    private static final float ICON_PADDING_DP = 6.0f;
    private static final float TITLE_BOTTOM_PADDING_DP = 8.0f;
    private static final int TITLE_BOLD = 1;

    final LinearLayout row;
    final TextView title;
    final ImageView zoomIcon;
    final ImageView deleteIcon;
    final ImageView copyIcon;
    final ImageView overflowIcon;
    final int iconSize;

    LogTitleBar(Activity activity, int textColor, float density, int side, int padding) {
        this.iconSize = Px.of(DELETE_ICON_SIZE_DP, density);
        int iconPadding = Px.of(ICON_PADDING_DP, density);
        this.row = new LinearLayout(activity);
        this.row.setOrientation(LinearLayout.HORIZONTAL);
        this.row.setGravity(Gravity.CENTER_VERTICAL);
        this.row.setPadding(side, padding, side, Px.of(TITLE_BOTTOM_PADDING_DP, density));
        this.title = new TextView(activity);
        this.title.setText(EverydayApp.s(R.string.str_45));
        this.title.setTextSize(TITLE_SIZE_SP);
        this.title.setTextColor(textColor);
        this.title.setTypeface(null, TITLE_BOLD);
        this.row.addView(this.title, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.zoomIcon = iconFor(activity, R.drawable.ic_log_zoom, textColor, iconPadding);
        this.row.addView(this.zoomIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
        this.deleteIcon = iconFor(activity, R.drawable.ic_log_delete, textColor, iconPadding);
        this.row.addView(this.deleteIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
        this.copyIcon = iconFor(activity, R.drawable.ic_copy, textColor, iconPadding);
        this.row.addView(this.copyIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
        this.overflowIcon = LogOverflowMenu.createIcon(activity, textColor, this.iconSize);
        this.row.addView(this.overflowIcon, new LinearLayout.LayoutParams(this.iconSize, this.iconSize));
    }

    private static ImageView iconFor(Activity activity, int drawable, int color, int padding) {
        ImageView icon = new ImageView(activity);
        icon.setImageResource(drawable);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        icon.setPadding(padding, padding, padding, padding);
        return icon;
    }
}
