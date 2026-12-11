package com.everyday.reminder;

import android.content.Context;
import android.graphics.Bitmap;
import java.net.URI;
import java.util.Locale;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
final class Favicon {
    private static final Pattern HAS_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.\\-]*://.*");

    /* loaded from: classes.dex */
    interface Callback {
        void onSucceeded(Bitmap bitmap);

        void onFailed();

        void onRound1Failed();
    }

    private Favicon() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String hostFor(String str) {
        if (str == null) {
            return null;
        }
        String trim = str.trim();
        if (trim.isEmpty()) {
            return null;
        }
        if (!HAS_SCHEME.matcher(trim).matches()) {
            trim = "https://" + trim;
        }
        try {
            String host = new URI(trim).getHost();
            if (host == null || host.isEmpty()) {
                return null;
            }
            return host.toLowerCase(Locale.US);
        } catch (Exception e) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: package-private */
    public static void fetch(Context context, final String str, final Callback callback) {
        final Context applicationContext = context.getApplicationContext();
        synchronized (FaviconQueue.LOCK) {
            if (FaviconQueue.isInFlight(str)) {
                FaviconQueue.addWaiter(str, callback);
                return;
            }
            FaviconQueue.markInFlight(str);
            Workers.IO.execute(new FaviconFetchTask(applicationContext, str, callback));
        }
    }
}
