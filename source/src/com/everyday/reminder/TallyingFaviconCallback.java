package com.everyday.reminder;

import android.graphics.Bitmap;

final class TallyingFaviconCallback implements Favicon.Callback {
    private final MainActivity activity;
    private final Favicon.Callback delegate;

    TallyingFaviconCallback(MainActivity activity, Favicon.Callback delegate) {
        this.activity = activity;
        this.delegate = delegate;
    }

    @Override
    public void onSucceeded(Bitmap bitmap) {
        activity.siteTally.record(true);
        delegate.onSucceeded(bitmap);
    }

    @Override
    public void onFailed() {
        activity.siteTally.record(false);
        delegate.onFailed();
    }

    @Override
    public void onRound1Failed() {
        delegate.onRound1Failed();
    }
}
