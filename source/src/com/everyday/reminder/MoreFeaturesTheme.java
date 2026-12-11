package com.everyday.reminder;

import static com.everyday.reminder.MoreFeaturesDialog.*;
import static com.everyday.reminder.MoreFeaturesLayout.*;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;

/** 「更多功能」的配色與主題重繪：依深淺主題套用背景與文字顏色，並以漸變過渡。 */
final class MoreFeaturesTheme {
    private static final long TRANSITION_MS = 1000L;
    private static final long HEIGHT_SETTLE_MS = 50L;

    private MoreFeaturesTheme() {
    }

    static int[] targetColors(MainActivity activity) {
        boolean dark = ThemeController.isDark(activity);
        int bg = dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG;
        int ink = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        return new int[] {bg, ink};
    }

    static int[] storedColors(Dialog dialog, int[] fallback) {
        Object stored = dialog.getWindow().getDecorView().getTag(R.id.more_colors);
        return stored instanceof int[] ? (int[]) stored : fallback;
    }

    static void storeColors(Dialog dialog, int[] colors) {
        dialog.getWindow().getDecorView().setTag(R.id.more_colors, colors);
    }

    static void paint(final MainActivity activity, final Dialog dialog, int bg, int ink) {
        final float density = activity.getResources().getDisplayMetrics().density;
        final LinearLayout root = buildRoot(activity, dialog, ink, density);
        animateChanges(root);
        dialog.setContentView(scrollable(root));
        Window window = dialog.getWindow();
        GradientDrawable surface = DialogStyle.roundedSurface(activity, bg);
        window.setBackgroundDrawable(surface);
        window.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        window.setLayout(DialogStyle.fittedWidth(activity), LinearLayout.LayoutParams.WRAP_CONTENT);
        ButtonLabelFit.apply(activity, root);
        root.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!activity.aboutOpen) {
                    MoreHeightCache.remember(activity, measuredHeight(root, DialogStyle.fittedWidth(activity)));
                }
            }
        }, ButtonLabelFit.ANIM_DURATION_MS + HEIGHT_SETTLE_MS);
        window.getDecorView().setTag(MoreFeaturesSkin.collect(root, surface, MoreFeaturesButtons.STROKE_DP * density));
    }

    static void rebuild(final MainActivity activity, final Dialog dialog) {
        activity.aboutOpen = false;
        final int[] from = storedColors(dialog, targetColors(activity));
        final int[] to = targetColors(activity);
        paint(activity, dialog, from[0], from[1]);
        final MoreFeaturesSkin skin = (MoreFeaturesSkin) dialog.getWindow().getDecorView().getTag();
        final int versionColor = ThemeController.isDark(activity) ? Palette.LINK_DARK : Palette.LINK_LIGHT;
        final ArgbEvaluator evaluator = new ArgbEvaluator();
        ValueAnimator transition = ValueAnimator.ofFloat(0f, 1f);
        transition.setDuration(Motion.duration(activity, TRANSITION_MS));
        transition.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animator) {
                float fraction = ((Float) animator.getAnimatedValue()).floatValue();
                int bg = ((Integer) evaluator.evaluate(fraction, from[0], to[0])).intValue();
                int ink = ((Integer) evaluator.evaluate(fraction, from[1], to[1])).intValue();
                skin.recolor(bg, ink, versionColor);
            }
        });
        transition.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                storeColors(dialog, to);
            }
        });
        transition.start();
    }

    static void animateChanges(ViewGroup group) {
        android.animation.LayoutTransition transition = new android.animation.LayoutTransition();
        transition.disableTransitionType(android.animation.LayoutTransition.APPEARING);
        transition.disableTransitionType(android.animation.LayoutTransition.DISAPPEARING);
        transition.disableTransitionType(android.animation.LayoutTransition.CHANGE_APPEARING);
        transition.disableTransitionType(android.animation.LayoutTransition.CHANGE_DISAPPEARING);
        transition.setDuration(android.animation.LayoutTransition.CHANGING, ButtonLabelFit.ANIM_DURATION_MS);
        group.setLayoutTransition(transition);
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child instanceof ViewGroup) {
                animateChanges((ViewGroup) child);
            }
        }
    }

    static void repaint(MainActivity activity, Dialog dialog) {
        int[] colors = targetColors(activity);
        paint(activity, dialog, colors[0], colors[1]);
        storeColors(dialog, colors);
    }
}
