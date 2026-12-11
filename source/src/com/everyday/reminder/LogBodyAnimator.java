package com.everyday.reminder;

import android.view.View;
import android.widget.ScrollView;

final class LogBodyAnimator {
    private LogBodyAnimator() {
    }

    static void scrollBottomIntoView(ScrollView scroll, View view) {
        int[] viewLocation = new int[2];
        int[] scrollLocation = new int[2];
        view.getLocationInWindow(viewLocation);
        scroll.getLocationInWindow(scrollLocation);
        int overflow = (viewLocation[1] + view.getHeight()) - (scrollLocation[1] + scroll.getHeight());
        if (overflow > 0) {
            scroll.smoothScrollBy(0, overflow);
        }
    }
}
