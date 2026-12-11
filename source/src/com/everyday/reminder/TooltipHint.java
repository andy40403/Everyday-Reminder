package com.everyday.reminder;

import android.view.MotionEvent;
import android.view.View;

/** Shows a fixed tooltip on a view, and re-shows it after the finger lifts or the touch is cancelled. */
final class TooltipHint {
    private TooltipHint() {
    }

    private static float downRawX;
    private static float downRawY;
    private static final Runnable NOTHING = new Runnable() {
        @Override
        public void run() {
        }
    };

    static float downRawX() {
        return downRawX;
    }

    static float downRawY() {
        return downRawY;
    }

    static void attach(View view, final String text) {
        attachWithPress(view, text, NOTHING, NOTHING);
    }

    static void attachWithPress(final View view, final String text, final Runnable onDown, final Runnable onRelease) {
        view.setTooltipText(text);
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(final View touched, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    onDown.run();
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    onRelease.run();
                    touched.setTooltipText(null);
                    touched.post(new Runnable() {
                        @Override
                        public void run() {
                            touched.setTooltipText(text);
                        }
                    });
                }
                return false;
            }
        });
    }
}
