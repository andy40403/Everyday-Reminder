package com.everyday.reminder;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.EditText;

final class KeyboardWatcher {
    private static final float KEYBOARD_THRESHOLD_DP = 150.0f;

    private KeyboardWatcher() {
    }

    static void attach(MainActivity activity) {
        final View decorView = activity.getWindow().getDecorView();
        final float density = activity.getResources().getDisplayMetrics().density;
        decorView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            boolean wasOpen;

            @Override
            public void onGlobalLayout() {
                Rect visible = new Rect();
                decorView.getWindowVisibleDisplayFrame(visible);
                boolean open = ((float) (decorView.getRootView().getHeight() - visible.bottom)) > KEYBOARD_THRESHOLD_DP * density;
                if (this.wasOpen && !open) {
                    View currentFocus = activity.getCurrentFocus();
                    if (currentFocus instanceof EditText) {
                        InputFocus.dropFocus(activity, currentFocus);
                    }
                }
                this.wasOpen = open;
            }
        });
    }
}
