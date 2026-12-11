package com.everyday.reminder;

import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.graphics.drawable.GradientDrawable;
import android.widget.FrameLayout;
import android.widget.ImageView;

/** The square completion-record button at the bottom-left corner, sized to the add-site row. */
final class CompletionButton {
    private static final float ICON_DP = 36.0f;
    private static final float STROKE_DP = 1.5f;
    private static final float ELEVATION_DP = 4.0f;
    private static final float MARGIN_BOTTOM_DP = 16.0f;
    private static final float PRESS_SCALE = 1.2f;
    private static final float REST_SCALE = 1.0f;
    private static final long PRESS_MS = 120L;
    private static final int ICON_INDEX = 0;

    private CompletionButton() {
    }

    static void build(final MainActivity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        final FrameLayout button = new FrameLayout(activity);
        final ImageView icon = new ImageView(activity);
        icon.setImageResource(R.drawable.ic_completion_calendar);
        int iconSize = Px.of(ICON_DP, density);
        button.addView(icon, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
        button.setElevation(ELEVATION_DP * density);
        button.setClickable(true);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CompletionRecordDialog.show(activity);
            }
        });
        TooltipHint.attachWithPress(button, EverydayApp.s(R.string.str_completion_title), new Runnable() {
            @Override
            public void run() {
                pressDown(activity, icon);
            }
        }, new Runnable() {
            @Override
            public void run() {
                pressUp(icon);
            }
        });
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(0, 0, Gravity.BOTTOM | Gravity.START);
        params.leftMargin = activity.root.getPaddingLeft();
        params.bottomMargin = Px.of(MARGIN_BOTTOM_DP, density);
        ((FrameLayout) activity.frameView).addView(button, params);
        activity.completionButton = button;
        activity.frameView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                syncSize(activity, activity.addSiteBar.getHeight());
            }
        });
        repaint(activity);
    }

    static void repaint(MainActivity activity) {
        if (activity.addSiteBar != null) {
            syncSize(activity, activity.addSiteBar.getHeight());
        }
        boolean dark = ThemeController.isDark(activity);
        int fill = dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_BG;
        int ink = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        paint(activity, fill, ink);
        if (activity.completionButton != null) {
            activity.completionButton.setVisibility(CompletionGate.isVisible(activity) ? View.VISIBLE : View.GONE);
        }
    }

    static void paint(MainActivity activity, int fill, int ink) {
        if (activity.completionButton == null) {
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(fill);
        surface.setCornerRadius(CornerChoice.radiusPx(activity));
        surface.setStroke(Px.of(STROKE_DP, density), Palette.GREY);
        activity.completionButton.setBackground(surface);
        ((ImageView) activity.completionButton.getChildAt(ICON_INDEX)).setColorFilter(ink);
    }

    private static void pressDown(MainActivity activity, View icon) {
        Haptics.pulse(activity);
        icon.animate().scaleX(PRESS_SCALE).scaleY(PRESS_SCALE).setDuration(PRESS_MS).start();
    }

    private static void pressUp(View icon) {
        icon.animate().scaleX(REST_SCALE).scaleY(REST_SCALE).setDuration(PRESS_MS).start();
    }

    private static void syncSize(MainActivity activity, int size) {
        if (activity.completionButton == null || size <= 0) {
            return;
        }
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) activity.completionButton.getLayoutParams();
        if (params.width == size && params.height == size) {
            return;
        }
        params.width = size;
        params.height = size;
        activity.completionButton.setLayoutParams(params);
    }
}
