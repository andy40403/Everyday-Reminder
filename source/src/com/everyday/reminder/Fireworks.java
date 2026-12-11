package com.everyday.reminder;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import java.util.Random;

final class Fireworks {
    static final long DURATION_MS = 600L;
    private static final long TOTAL_MS = DURATION_MS;
    private static final long GROW_MS = 200L;
    private static final long SHRINK_MS = 200L;
    private static final float SCALE_UP = 1.25f;
    private static final int SPARK_COUNT = 8;
    private static final float SPARK_RADIUS_DP = 2.8f;
    private static final float SPARK_REACH_DP = 25.2f;
    private static final float SPARK_MARGIN_DP = 2.8f;
    private static final float HUE_RANGE = 360f;
    private static final float SATURATION = 0.9f;
    private static final float BRIGHTNESS = 0.95f;
    private static final Random RANDOM = new Random();

    private Fireworks() {
    }

    static void burstAt(float rawX, float rawY, ViewGroup window, float density) {
        int[] origin = new int[2];
        window.getLocationOnScreen(origin);
        int x = Math.round(rawX - origin[0]);
        int y = Math.round(rawY - origin[1]);
        int half = Math.round((SPARK_REACH_DP + SPARK_RADIUS_DP + SPARK_MARGIN_DP) * density);
        Rect where = new Rect(x - half, y - half, x + half, y + half);
        final Sparks sparks = new Sparks(randomVividColor(), density);
        sparks.setBounds(where);
        window.getOverlay().add(sparks);
        ValueAnimator progress = ValueAnimator.ofFloat(0f, 1f);
        progress.setDuration(TOTAL_MS);
        progress.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animator) {
                sparks.setProgress(((Float) animator.getAnimatedValue()).floatValue());
            }
        });
        progress.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                window.getOverlay().remove(sparks);
                window.invalidate();
            }
        });
        progress.start();
    }

    static void pulse(View label) {
        label.animate().scaleX(SCALE_UP).scaleY(SCALE_UP).setDuration(GROW_MS)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        label.animate().scaleX(1f).scaleY(1f).setDuration(SHRINK_MS).start();
                    }
                }).start();
    }

    private static int randomVividColor() {
        float[] hsv = {RANDOM.nextFloat() * HUE_RANGE, SATURATION, BRIGHTNESS};
        return Color.HSVToColor(hsv);
    }

    private static final class Sparks extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float reachPx;
        private final float radiusPx;
        private float progress;

        Sparks(int color, float density) {
            paint.setColor(color);
            reachPx = SPARK_REACH_DP * density;
            radiusPx = SPARK_RADIUS_DP * density;
        }

        void setProgress(float value) {
            this.progress = value;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float distance = reachPx * progress;
            paint.setAlpha(Math.round(255 * (1f - progress)));
            for (int index = 0; index < SPARK_COUNT; index++) {
                double angle = Math.toRadians(index * 360.0 / SPARK_COUNT);
                float x = cx + (float) (Math.cos(angle) * distance);
                float y = cy + (float) (Math.sin(angle) * distance);
                canvas.drawCircle(x, y, radiusPx * (1f - progress * 0.5f), paint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
