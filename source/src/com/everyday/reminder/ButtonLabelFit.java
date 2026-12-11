package com.everyday.reminder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import java.util.ArrayList;
import java.util.List;

final class ButtonLabelFit {
    private static final float MAX_SP = 24.0f;
    private static final float MIN_SP = 8.0f;
    private static final float STEP_SP = 0.5f;
    private static final float SAFETY_RATIO = 0.95f;
    private static final String LINE_BREAK = "\n";
    static final long ANIM_DURATION_MS = 200L;
    static final String WRAP_TAG = "wrap";
    private static float lastSp = -1f;
    private static ValueAnimator running;

    private ButtonLabelFit() {
    }

    static void apply(Activity activity, View root) {
        applyWithin(activity, root, MoreFeaturesDialog.contentWidth(activity));
    }

    static void applyToEach(Activity activity, List<Button> buttons, int[] maxWidths) {
        float density = activity.getResources().getDisplayMetrics().density;
        float size = MAX_SP;
        for (int index = 0; index < buttons.size(); index++) {
            Button button = buttons.get(index);
            button.setSingleLine(true);
            button.setMaxLines(1);
            button.setText(button.getText().toString().replace(LINE_BREAK, ""));
            int available = Math.round(maxWidths[index] * SAFETY_RATIO);
            size = Math.min(size, largestFit(button, available, density));
        }
        setAll(buttons, size, density);
    }

    static void applyWithin(Activity activity, View root, int maxWidth) {
        List<Button> buttons = new ArrayList<>();
        collect(root, buttons);
        if (buttons.isEmpty()) {
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        float size = MAX_SP;
        for (int index = 0; index < buttons.size(); index++) {
            Button button = buttons.get(index);
            if (WRAP_TAG.equals(button.getTag())) {
                button.setSingleLine(false);
                button.setMaxLines(2);
                continue;
            }
            button.setSingleLine(true);
            button.setMaxLines(1);
            button.setText(button.getText().toString().replace(LINE_BREAK, ""));
            size = Math.min(size, largestFit(button, availableWidth(button, maxWidth), density));
        }
        float start = lastSp > 0f ? lastSp : Core.prefs(activity).getFloat(Prefs.BUTTON_SP, MAX_SP);
        animateTo(buttons, start, size, density);
        lastSp = size;
        Core.prefs(activity).edit().putFloat(Prefs.BUTTON_SP, size).apply();
    }

    private static void animateTo(final List<Button> buttons, float from, float to, final float density) {
        if (running != null) {
            running.cancel();
        }
        if (from == to) {
            setAll(buttons, to, density);
            return;
        }
        setAll(buttons, from, density);
        final ValueAnimator animator = ValueAnimator.ofFloat(from, to);
        animator.setDuration(ANIM_DURATION_MS);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator update) {
                setAll(buttons, ((Float) update.getAnimatedValue()).floatValue(), density);
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator ended) {
                release(animator);
            }

            @Override
            public void onAnimationCancel(Animator canceled) {
                release(animator);
            }
        });
        running = animator;
        animator.start();
    }

    static void cancel() {
        if (running != null) {
            running.cancel();
            running = null;
        }
    }

    private static void release(ValueAnimator animator) {
        animator.removeAllUpdateListeners();
        animator.removeAllListeners();
        if (running == animator) {
            running = null;
        }
    }

    /** A button in a side-by-side row only gets its share of the row, minus the gaps. */
    private static int availableWidth(Button button, int maxWidth) {
        android.view.ViewParent parent = button.getParent();
        if (parent instanceof android.widget.LinearLayout
                && ((android.widget.LinearLayout) parent).getOrientation() == android.widget.LinearLayout.HORIZONTAL
                && ((ViewGroup) parent).getChildCount() > 1) {
            return Math.round(maxWidth * SAFETY_RATIO) / ((ViewGroup) parent).getChildCount();
        }
        return maxWidth;
    }

    private static void collect(View view, List<Button> buttons) {
        if (view instanceof Button) {
            buttons.add((Button) view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                collect(group.getChildAt(index), buttons);
            }
        }
    }

    private static float largestFit(Button button, int available, float density) {
        float full = widthAt(button, MAX_SP, density);
        if (full <= available) {
            return MAX_SP;
        }
        float guess = snapDown(MAX_SP * available / full);
        while (guess + STEP_SP <= MAX_SP && widthAt(button, guess + STEP_SP, density) <= available) {
            guess += STEP_SP;
        }
        while (guess > MIN_SP && widthAt(button, guess, density) > available) {
            guess -= STEP_SP;
        }
        return Math.max(guess, MIN_SP);
    }

    private static float snapDown(float sp) {
        float clamped = Math.max(MIN_SP, Math.min(MAX_SP, sp));
        return (float) (MIN_SP + Math.floor((clamped - MIN_SP) / STEP_SP) * STEP_SP);
    }

    private static int widthAt(Button button, float sp, float density) {
        button.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp * density);
        button.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        return button.getMeasuredWidth();
    }

    private static void setAll(List<Button> buttons, float sp, float density) {
        for (int index = 0; index < buttons.size(); index++) {
            buttons.get(index).setTextSize(TypedValue.COMPLEX_UNIT_PX, sp * density);
        }
    }
}
