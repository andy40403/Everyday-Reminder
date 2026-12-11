package com.everyday.reminder;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Downloads one favicon from a provider and scales small icons up to the minimum side length. */
final class FaviconDownloader {
    private static final int MIN_SIDE_PX = 64;
    private static final int PRIMARY_PROVIDER_INDEX = 0;
    private static final String PRIMARY_URL_PREFIX = "https://a.favicon.im/";
    private static final String PRIMARY_URL_SUFFIX = "?throw-error-on-404=true&larger=true";
    private static final String FALLBACK_URL_PREFIX = "https://logoapi.sh/icon/";
    private static final String FALLBACK_URL_SUFFIX = ".png?size=128";

    private FaviconDownloader() {
    }

    static String urlFor(int providerIndex, String host) {
        if (providerIndex == PRIMARY_PROVIDER_INDEX) {
            return PRIMARY_URL_PREFIX + host + PRIMARY_URL_SUFFIX;
        }
        return FALLBACK_URL_PREFIX + host + FALLBACK_URL_SUFFIX;
    }

    static Bitmap download(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(Constants.FAVICON_CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(Constants.FAVICON_READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);
            if (connection.getResponseCode() != Constants.HTTP_STATUS_OK) {
                return null;
            }
            return fitMinSize(decodeResponse(connection), MIN_SIDE_PX);
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static Bitmap decodeResponse(HttpURLConnection connection) throws IOException {
        InputStream stream = connection.getInputStream();
        Bitmap decoded = BitmapFactory.decodeStream(stream);
        stream.close();
        return decoded;
    }

    private static Bitmap fitMinSize(Bitmap bitmap, int minSidePx) {
        if (bitmap == null) {
            return null;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int max = Math.max(width, height);
        if (max > 0 && max < minSidePx) {
            float scale = minSidePx / max;
            return Bitmap.createScaledBitmap(bitmap,
                    Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale)), true);
        }
        return bitmap;
    }
}
