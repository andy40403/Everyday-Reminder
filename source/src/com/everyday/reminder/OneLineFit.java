package com.everyday.reminder;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** Shrinks each text to one line within its width; wraps only when even the smallest size cannot fit. */
final class OneLineFit {
    private static final float MIN_SP = 10.0f;
    private static final int SEARCH_STEPS = 12;
    private static final int WRAP_MAX_LINES = 3;

    private OneLineFit() {
    }

    static void applyTo(View root, float density) {
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyTo(group.getChildAt(i), density);
            }
        } else if (root instanceof TextView) {
            fit((TextView) root, density);
        }
    }

    private static void fit(TextView view, float density) {
        view.setSingleLine(true);
        int width = view.getWidth() - view.getCompoundPaddingLeft() - view.getCompoundPaddingRight();
        if (width <= 0) {
            return;
        }
        String text = view.getText().toString();
        float max = view.getTextSize();
        float min = Math.min(max, MIN_SP * density);
        if (fitsAt(view, text, max, width)) {
            return;
        }
        float low = min;
        float high = max;
        for (int step = 0; step < SEARCH_STEPS; step++) {
            float mid = (low + high) / 2.0f;
            if (fitsAt(view, text, mid, width)) {
                low = mid;
            } else {
                high = mid;
            }
        }
        if (fitsAt(view, text, low, width)) {
            view.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, low);
        } else {
            view.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, min);
            view.setSingleLine(false);
            view.setMaxLines(WRAP_MAX_LINES);
        }
    }

    private static boolean fitsAt(TextView view, String text, float size, int width) {
        view.getPaint().setTextSize(size);
        return view.getPaint().measureText(text) <= width;
    }
}
