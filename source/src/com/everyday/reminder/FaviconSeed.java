package com.everyday.reminder;

import android.content.Context;
import android.graphics.Bitmap;
import android.widget.ImageView;

/** Chooses what a site icon shows before any network result arrives: a cached bitmap, or a placeholder tint. */
final class FaviconSeed {
    private FaviconSeed() {
    }

    static int placeholderColor(Context context, String host) {
        return FaviconCache.hasFail(context, host) ? R.color.favicon_fail : R.color.ink;
    }

    static void paintCached(ImageView view, Bitmap bitmap) {
        view.clearColorFilter();
        IconFrame.raiseBorder(view);
        view.setImageBitmap(bitmap);
    }
}
