package com.everyday.reminder;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

/** Shows the outcome of a favicon download on one site icon. */
final class FaviconCallback implements Favicon.Callback {
    private static final long FALLBACK_SHOW_MS = 3000L;

    private final MainActivity activity;
    private final ImageView view;
    private final Bitmap cached;
    FaviconCallback(MainActivity activity, ImageView view, Bitmap cached) {
        this.activity = activity;
        this.view = view;
        this.cached = cached;
    }

    @Override
    public void onRound1Failed() {
        if (isAlive()) {
            FaviconFallback.show(activity, view, R.color.favicon_round1);
        }
    }

    @Override
    public void onSucceeded(Bitmap bitmap) {
        if (isAlive()) {
            FaviconSeed.paintCached(view, bitmap);
        }
    }

    @Override
    public void onFailed() {
        if (isAlive()) {
            showFailure();
        }
    }

    private void showFailure() {
        FaviconFallback.show(activity, view, R.color.favicon_fail);
        if (cached != null) {
            scheduleCachedReveal();
        }
    }

    private void scheduleCachedReveal() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isAlive()) {
                    FaviconSeed.paintCached(view, cached);
                }
            }
        }, FALLBACK_SHOW_MS);
    }

    private boolean isAlive() {
        return !activity.isFinishing() && !activity.isDestroyed();
    }
}
