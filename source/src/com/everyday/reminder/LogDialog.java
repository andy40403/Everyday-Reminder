package com.everyday.reminder;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

final class LogDialog {
    static final int FOCUS_DOWN = 130;
    private static final float PADDING_DP = 16.0f;
    private static final float SIDE_PADDING_DP = 24.0f;
    static final float EMPTY_TEXT_SIZE_SP = 13.0f;
    private static final float ICON_SIZE_DP = 40.0f;

    private LogDialog() {
    }

    private static final float CLOSE_TEXT_SP = 16.0f;
    private static final float CLOSE_BOTTOM_DP = 12.0f;

    private static android.view.View closeRow(Activity activity, final android.app.Dialog dialog, int textColor, float density) {
        TextView close = new TextView(activity);
        close.setText(EverydayApp.s(R.string.str_44));
        close.setTextColor(textColor);
        close.setTextSize(CLOSE_TEXT_SP);
        close.setTypeface(null, android.graphics.Typeface.BOLD);
        close.setGravity(android.view.Gravity.END);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        android.widget.LinearLayout row = new android.widget.LinearLayout(activity);
        row.setGravity(android.view.Gravity.END);
        int closeSide = Px.of(SIDE_PADDING_DP, density);
        row.setPadding(closeSide, 0, closeSide, Px.of(CLOSE_BOTTOM_DP, density));
        row.addView(close, new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private static void applyLogSurface(Activity activity, android.app.Dialog dialog, int backgroundColor) {
        android.graphics.drawable.GradientDrawable surface = DialogStyle.roundedSurface(activity, backgroundColor);
        dialog.getWindow().setBackgroundDrawable(surface);
        dialog.getWindow().setFormat(android.graphics.PixelFormat.TRANSLUCENT);
    }

    private static final int NO_WINDOW_ANIMATION = 0;
    static final float EMPTY_PAD_DP = 24.0f;

    static void fitHeightToContent(Activity activity, android.app.Dialog dialog, List<String> lines) {
        int height = lines.isEmpty() ? ViewGroup.LayoutParams.WRAP_CONTENT : logWindowHeight(activity);
        dialog.getWindow().setLayout(DialogStyle.fittedWidth(activity), height);
    }

    private static int logWindowHeight(Activity activity) {
        int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
        android.app.Dialog moreFeatures = activity instanceof MainActivity ? ((MainActivity) activity).openMoreFeatures : null;
        if (moreFeatures == null) {
            return screenHeight;
        }
        return Math.min(screenHeight, moreFeatures.getWindow().getDecorView().getHeight());
    }

    static void show(final Activity activity) {
        boolean dark = ThemeController.isDark(activity);
        final int textColor = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        int backgroundColor = dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG;
        final int updateColor = ThemeController.isDark(activity) ? Palette.LINK_DARK : Palette.LINK_LIGHT;
        final float density = activity.getResources().getDisplayMetrics().density;
        int padding = Px.of(PADDING_DP, density);
        int side = Px.of(SIDE_PADDING_DP, density);
        final ArrayList<String> lines = new ArrayList<>();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(backgroundColor);

        LogTitleBar bar = new LogTitleBar(activity, textColor, density, side, padding);
        final TextView title = bar.title;
        final ImageView zoomIcon = bar.zoomIcon;
        final ImageView deleteIcon = bar.deleteIcon;
        final ImageView copyIcon = bar.copyIcon;
        final ImageView overflowIcon = bar.overflowIcon;
        final int deleteSize = bar.iconSize;
        root.addView(bar.row);

        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(side, 0, side, padding);
        final ScrollView scroll = new ScrollView(activity);
        scroll.addView(content);
        final FrameLayout holder = new FrameLayout(activity);
        holder.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(holder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        final android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        final LogContentRenderer renderer = new LogContentRenderer(activity, content, scroll, holder,
                dialog, lines, textColor, backgroundColor, density, deleteIcon, copyIcon);
        final LogLoader loader = new LogLoader(activity, lines, renderer);
        zoomIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (LogTextSizePicker.dismissedJustNow()) {
                    return;
                }
                LogTextSizePicker.show(activity, zoomIcon, textColor, density, renderer);
            }
        });
        final Runnable presentDialog = new Runnable() {
            @Override
            public void run() {
                applyLogSurface(activity, dialog, backgroundColor);
                dialog.getWindow().setGravity(Gravity.CENTER);
                dialog.show();
                DialogStyle.dismissOnOutsideTouch(dialog);
                DialogStyle.firstHint(activity, "log", true);
            }
        };
        loader.loadThen(presentDialog);

        new LogTapConfirm(activity, deleteIcon, copyIcon, lines, textColor, updateColor, loader).bind();

        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(closeRow(activity, dialog, textColor, density));
        dialog.setContentView(root);
        dialog.getWindow().setWindowAnimations(NO_WINDOW_ANIMATION);
        if (!LogOverflowMenu.titleFitsOneLine(activity, title, padding, deleteSize)) {
            LogOverflowMenu.collapse(zoomIcon, deleteIcon, copyIcon, overflowIcon);
        }
        LogOverflowMenu.bind(activity, overflowIcon, lines, backgroundColor, textColor, density,
                new Runnable() {
                    @Override
                    public void run() {
                        LogTextSizePicker.show(activity, overflowIcon, textColor, density, renderer);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        deleteIcon.performClick();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        copyIcon.performClick();
                    }
                });
    }
}
