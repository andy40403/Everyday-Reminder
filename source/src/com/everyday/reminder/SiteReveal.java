package com.everyday.reminder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ScrollView;

/** After an undo, scrolls the restored site fully into view and then fades it in. */
final class SiteReveal {
    private static final float MARGIN_DP = 12.0f;
    private static final long SCROLL_MS = 260L;
    private static final long FADE_MS = 220L;

    private SiteReveal() {
    }

    static void reveal(final MainActivity activity, final int site) {
        final ScrollView scroll = (ScrollView) activity.scrollView;
        scroll.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                scroll.getViewTreeObserver().removeOnPreDrawListener(this);
                if (site >= 1 && site <= activity.siteRows.size()) {
                    scrollThenFade(activity, scroll, activity.siteRows.get(site - 1).block);
                }
                return true;
            }
        });
    }

    private static void scrollThenFade(MainActivity activity, ScrollView scroll, View block) {
        int margin = Math.round(MARGIN_DP * scroll.getResources().getDisplayMetrics().density);
        int visibleHeight = scroll.getHeight() - scroll.getPaddingBottom();
        int current = scroll.getScrollY();
        int blockTop = screenTop(block) - screenTop(scroll) + current;
        int blockBottom = blockTop + block.getHeight();
        int target = current;
        if (blockTop < current + margin) {
            target = blockTop - margin;
        } else if (blockBottom > current + visibleHeight - margin) {
            target = blockBottom - visibleHeight + margin;
        }
        int maxScroll = Math.max(0, scroll.getChildAt(0).getHeight() - visibleHeight);
        animateScroll(scroll, block, current, Math.max(0, Math.min(target, maxScroll)));
    }

    private static void animateScroll(final ScrollView scroll, final View block, int from, int to) {
        ValueAnimator animator = ValueAnimator.ofInt(from, to);
        animator.setDuration(Motion.duration(scroll.getContext(), SCROLL_MS));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator update) {
                scroll.scrollTo(0, (Integer) update.getAnimatedValue());
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                fadeIn(block);
            }
        });
        animator.start();
    }

    private static void fadeIn(View block) {
        block.setAlpha(0f);
        block.animate().alpha(1f).setDuration(Motion.duration(block.getContext(), FADE_MS)).start();
    }

    private static int screenTop(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1];
    }
}
