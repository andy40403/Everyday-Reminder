package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Stores favicon PNG files and failure markers on disk, and keeps decoded bitmaps in memory. */
final class FaviconCache {
    private static final long FAIL_TTL_MS = 86400000L;
    private static final int MEMORY_CACHE_ENTRIES = 32;
    private static final int PNG_QUALITY = 100;
    private static final String FAVICON_DIR_NAME = "favicons";
    private static final String PNG_SUFFIX = ".png";
    private static final String FAIL_SUFFIX = ".fail";
    private static final String UNSAFE_NAME_CHARS = "[^a-zA-Z0-9.\\-]";
    private static final String UNSAFE_NAME_REPLACEMENT = "_";
    private static final int CURRENT_SCHEMA = 2;
    private static final int MISSING_SCHEMA = 0;
    private static final LruCache<String, Bitmap> MEM = new LruCache<>(MEMORY_CACHE_ENTRIES);

    private FaviconCache() {
    }

    static File pngFile(Context context, String host) {
        return new File(directory(context), safeName(host) + PNG_SUFFIX);
    }

    static File failFile(Context context, String host) {
        return new File(directory(context), safeName(host) + FAIL_SUFFIX);
    }

    static boolean hasFail(Context context, String host) {
        return failFile(context, host).exists();
    }

    static boolean recentlyFailed(Context context, String host) {
        File failMarker = failFile(context, host);
        return failMarker.exists() && System.currentTimeMillis() - failMarker.lastModified() < FAIL_TTL_MS;
    }

    static Bitmap loadCached(Context context, String host) {
        Bitmap inMemory = MEM.get(host);
        if (inMemory != null) {
            return inMemory;
        }
        File png = pngFile(context, host);
        if (!png.exists()) {
            return null;
        }
        Bitmap decoded = BitmapFactory.decodeFile(png.getAbsolutePath());
        if (decoded != null) {
            MEM.put(host, decoded);
        }
        return decoded;
    }

    static void saveDownloaded(Context context, String host, Bitmap bitmap) {
        try {
            writePng(context, host, bitmap);
        } catch (IOException e) {
            return;
        }
        failFile(context, host).delete();
        memorize(host, bitmap);
    }

    static void recordFailure(Context context, String host) {
        if (pngFile(context, host).exists()) {
            return;
        }
        try {
            new FileOutputStream(failFile(context, host)).close();
        } catch (IOException e) {
            return;
        }
    }

    private static void writePng(Context context, String host, Bitmap bitmap) throws IOException {
        FileOutputStream stream = new FileOutputStream(pngFile(context, host));
        bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream);
        stream.close();
    }

    static void memorize(String host, Bitmap bitmap) {
        MEM.put(host, bitmap);
    }

    static void migrateIfNeeded(Context context) {
        Context applicationContext = context.getApplicationContext();
        SharedPreferences prefs = Core.prefs(applicationContext);
        if (prefs.getInt(Prefs.FAVICON_SCHEMA, MISSING_SCHEMA) < CURRENT_SCHEMA) {
            deleteAllFiles(directory(applicationContext));
            prefs.edit().putInt(Prefs.FAVICON_SCHEMA, CURRENT_SCHEMA).apply();
        }
    }

    private static void deleteAllFiles(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            file.delete();
        }
    }

    private static File directory(Context context) {
        File directory = new File(context.getFilesDir(), FAVICON_DIR_NAME);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        return directory;
    }

    private static String safeName(String host) {
        return host.replaceAll(UNSAFE_NAME_CHARS, UNSAFE_NAME_REPLACEMENT);
    }
}
