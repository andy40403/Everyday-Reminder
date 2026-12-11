package com.everyday.reminder;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import java.util.List;

/** Background job that downloads one favicon from the providers in order, stores the outcome, and notifies callers on the main thread. */
final class FaviconFetchTask implements Runnable {
    private static final int PROVIDER_COUNT = 2;
    private static final int FIRST_PROVIDER_INDEX = 0;
    private static final int ATTEMPTS_PER_PROVIDER = 2;
    private static final long RETRY_DELAY_MS = 3000L;

    private final Context applicationContext;
    private final String host;
    private final Favicon.Callback callback;

    FaviconFetchTask(Context applicationContext, String host, Favicon.Callback callback) {
        this.applicationContext = applicationContext;
        this.host = host;
        this.callback = callback;
    }

    @Override
    public void run() {
        Bitmap bitmap = downloadFromProviders();
        persist(bitmap);
        complete(bitmap);
    }

    private Bitmap downloadFromProviders() {
        Bitmap bitmap = null;
        for (int provider = 0; provider < PROVIDER_COUNT && bitmap == null; provider++) {
            bitmap = downloadFromProvider(provider);
            if (bitmap == null && provider == FIRST_PROVIDER_INDEX) {
                postToMain(new Runnable() {
                    @Override
                    public void run() {
                        callback.onRound1Failed();
                    }
                });
            }
        }
        return bitmap;
    }

    private Bitmap downloadFromProvider(int provider) {
        Bitmap bitmap = null;
        for (int attempt = 0; attempt < ATTEMPTS_PER_PROVIDER && bitmap == null; attempt++) {
            if (attempt > 0) {
                sleepBeforeRetry();
            }
            bitmap = FaviconDownloader.download(FaviconDownloader.urlFor(provider, host));
        }
        return bitmap;
    }

    private void sleepBeforeRetry() {
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException interrupted) {
            // Original behavior: an interrupted wait simply continues with the next attempt.
        }
    }

    private void persist(Bitmap bitmap) {
        if (bitmap == null) {
            FaviconCache.recordFailure(applicationContext, host);
            return;
        }
        FaviconCache.saveDownloaded(applicationContext, host, bitmap);
    }

    private void complete(final Bitmap bitmap) {
        final List<Favicon.Callback> waiters;
        synchronized (FaviconQueue.LOCK) {
            waiters = FaviconQueue.waitersOf(host);
            FaviconQueue.release(host);
        }
        postToMain(new Runnable() {
            @Override
            public void run() {
                notifyOutcome(callback, bitmap);
                for (Favicon.Callback waiter : waiters) {
                    notifyOutcome(waiter, bitmap);
                }
            }
        });
    }

    private static void notifyOutcome(Favicon.Callback target, Bitmap bitmap) {
        if (bitmap == null) {
            target.onFailed();
        } else {
            target.onSucceeded(bitmap);
        }
    }

    private static void postToMain(Runnable action) {
        new Handler(Looper.getMainLooper()).post(action);
    }
}
