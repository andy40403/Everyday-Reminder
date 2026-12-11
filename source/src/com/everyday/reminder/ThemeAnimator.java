package com.everyday.reminder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;

/** Animates the whole screen from one theme to the other, then settles the menu style. */
final class ThemeAnimator {
    private static final long DURATION_MS = 1000L;
    private static final float PROGRESS_START = 0.0f;
    private static final float PROGRESS_END = 1.0f;
    private static final float SWITCH_POINT = 0.5f;

    private ThemeAnimator() {
    }

    static void animateToDark(MainActivity activity) {
        play(activity, new Transition(
                Palette.LIGHT_BG, ThemeController.darkBackground(activity), Palette.LIGHT_TEXT, Palette.DARK_TEXT,
                ThemeTone.LIGHT, ThemeTone.DARK));
    }

    static void animateToLight(MainActivity activity) {
        play(activity, new Transition(
                ThemeController.darkBackground(activity), Palette.LIGHT_BG, Palette.DARK_TEXT, Palette.LIGHT_TEXT,
                ThemeTone.DARK, ThemeTone.LIGHT));
    }

    private static void play(final MainActivity activity, final Transition transition) {
        final ArgbEvaluator evaluator = new ArgbEvaluator();
        ValueAnimator animator = ValueAnimator.ofFloat(PROGRESS_START, PROGRESS_END);
        animator.setDuration(Motion.duration(activity, DURATION_MS));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                float progress = (Float) valueAnimator.getAnimatedValue();
                int background = evaluate(evaluator, progress, transition.fromBackground, transition.toBackground);
                int text = evaluate(evaluator, progress, transition.fromText, transition.toText);
                ThemeTone tone = progress >= SWITCH_POINT ? transition.toTone : transition.fromTone;
                ThemePainter.paintTheme(activity, background, text, tone);
                CompletionButton.paint(activity, background, text);
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                transition.toTone.applyMenuStyle(activity);
            }
        });
        animator.start();
    }

    private static int evaluate(ArgbEvaluator evaluator, float progress, int from, int to) {
        return (Integer) evaluator.evaluate(progress, from, to);
    }

    /** Immutable description of one theme change: colors and the tone at each end. */
    private static final class Transition {
        final int fromBackground;
        final int toBackground;
        final int fromText;
        final int toText;
        final ThemeTone fromTone;
        final ThemeTone toTone;

        Transition(int fromBackground, int toBackground, int fromText, int toText,
                   ThemeTone fromTone, ThemeTone toTone) {
            this.fromBackground = fromBackground;
            this.toBackground = toBackground;
            this.fromText = fromText;
            this.toText = toText;
            this.fromTone = fromTone;
            this.toTone = toTone;
        }
    }
}
