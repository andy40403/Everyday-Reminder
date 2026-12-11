package com.everyday.reminder;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

/** Paints the surfaces of the main screen with the theme colors: backgrounds, text, dividers, icon outlines, and overflow tint. */
final class ThemePainter {
    private static final String OVERFLOW_CLASS_MARK = "Overflow";

    private ThemePainter() {
    }

    static void paintBackgrounds(MainActivity activity, int background) {
        activity.getWindow().setBackgroundDrawable(new ColorDrawable(background));
        activity.scrollView.setBackgroundColor(background);
        activity.frameView.setBackgroundColor(background);
        if (activity.getActionBar() != null) {
            activity.getActionBar().setBackgroundDrawable(new ColorDrawable(background));
        }
    }

    static void paintTextColors(MainActivity activity, int text) {
        for (EditText editText : SiteViews.allEdits(activity)) {
            editText.setTextColor(text);
        }
        if (activity.getActionBar() != null) {
            SpannableString title = new SpannableString(activity.titleText);
            title.setSpan(new ForegroundColorSpan(text), 0, title.length(), 0);
            activity.getActionBar().setTitle(title);
        }
    }

    static void paintUnderlines(MainActivity activity) {
        ColorStateList tint = ColorStateList.valueOf(activity.getResources().getColor(R.color.line));
        for (EditText editText : SiteViews.allEdits(activity)) {
            editText.setBackgroundTintList(tint);
        }
    }

    static void paintIconStrokes(MainActivity activity, int color) {
        int strokeWidth = Math.round(activity.getResources().getDisplayMetrics().density);
        for (ImageView icon : SiteViews.allIcons(activity)) {
            ensureGradientBackground(icon);
            ((GradientDrawable) icon.getBackground().mutate()).setStroke(strokeWidth, color);
            CornerChoice.clipToRadius(icon);
        }
    }

    /** Applies the current corner radius to every site icon background. */
    static void repaintIconCorners(MainActivity activity) {
        float radius = CornerChoice.radiusPx(activity);
        for (ImageView icon : SiteViews.allIcons(activity)) {
            if (icon.getBackground() instanceof GradientDrawable) {
                ((GradientDrawable) icon.getBackground()).setCornerRadius(radius);
            }
            if (icon.getForeground() instanceof GradientDrawable) {
                ((GradientDrawable) icon.getForeground()).setCornerRadius(radius);
            }
            icon.invalidateOutline();
        }
    }

    static void tintOverflow(View view, int color) {
        if ((view instanceof ImageView) && view.getClass().getSimpleName().contains(OVERFLOW_CLASS_MARK)) {
            ((ImageView) view).setColorFilter(color, PorterDuff.Mode.SRC_IN);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                tintOverflow(group.getChildAt(index), color);
            }
        }
    }

    private static void ensureGradientBackground(ImageView icon) {
        if (icon.getBackground() instanceof GradientDrawable) {
            return;
        }
        GradientDrawable fresh = new GradientDrawable();
        fresh.setShape(GradientDrawable.RECTANGLE);
        fresh.setColor(Color.TRANSPARENT);
        fresh.setCornerRadius(CornerChoice.radiusPx(icon.getContext()));
        icon.setBackground(fresh);
    }

    static void tintIcons(MainActivity activity, int color) {
        for (ImageView icon : SiteViews.allAddins(activity)) {
            icon.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        }
        if (color != activity.overflowColor) {
            activity.overflowColor = color;
            tintOverflow(activity.getWindow().getDecorView(), color);
        }
    }

    static void paintTheme(MainActivity activity, int background, int text, ThemeTone tone) {
        paintBackgrounds(activity, background);
        paintTextColors(activity, text);
        paintUnderlines(activity);
        paintIconStrokes(activity, tone.strokeColor());
        activity.systemBars.paintColors(activity, background);
        tone.applyBarIcons(activity.systemBars, activity);
        tintIcons(activity, text);
        activity.siteUndo.paint(background, text);
    }
}
