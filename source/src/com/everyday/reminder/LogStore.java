package com.everyday.reminder;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class LogStore {
    static final String FILE_NAME = "app_log.txt";
    static final int KEEP_LINES = 1000;

    private static final Pattern OLD_TIME_PATTERN = Pattern.compile("(\\d{2})[-/](\\d{2}) (\\d{2}:\\d{2}:\\d{2})");
    private static final Object LOCK = new Object();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    interface LogCallback {
        void onLines(List<String> lines);
    }
    private static final int DATE_PREFIX_LENGTH = 10;
    private static final int TRIM_SLACK_LINES = 200;
    private static final int UNKNOWN_LINE_COUNT = -1;
    private static int storedLines = UNKNOWN_LINE_COUNT;

    private LogStore() {
    }

    static void append(Context context, final LogEvent event, final String argument) {
        final Context appContext = context.getApplicationContext();
        final String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        final String argumentPart = argument.isEmpty() ? "" : "  " + argument;
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                synchronized (LOCK) {
                    appendLine(appContext, timestamp + "  " + event.name() + argumentPart + "\n");
                }
            }
        });
    }

    private static void appendLine(Context appContext, String line) {
        if (storedLines == UNKNOWN_LINE_COUNT) {
            storedLines = countStoredLines(appContext);
        }
        appendRaw(appContext, line);
        storedLines++;
        if (storedLines > KEEP_LINES + TRIM_SLACK_LINES) {
            writeLines(appContext, readLines(appContext));
        }
    }

    private static int countStoredLines(Context appContext) {
        File file = new File(appContext.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            return 0;
        }
        int count = 0;
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            try {
                while (reader.readLine() != null) {
                    count++;
                }
            } finally {
                reader.close();
            }
        } catch (Exception e) {
            return 0;
        }
        return count;
    }

    static void clearAsync(Context context, final Runnable done) {
        final Context appContext = context.getApplicationContext();
        final Handler handler = new Handler(Looper.getMainLooper());
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                synchronized (LOCK) {
                    writeLines(appContext, new ArrayList<String>());
                }
                handler.post(done);
            }
        });
    }

    static void readAsync(Context context, final LogCallback callback) {
        final Context appContext = context.getApplicationContext();
        final Handler handler = new Handler(Looper.getMainLooper());
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                final List<String> lines = readLines(appContext);
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onLines(lines);
                    }
                });
            }
        });
    }

    static List<String> readLines(Context context) {
        Context appContext = context.getApplicationContext();
        List<String> kept = new ArrayList<>();
        File file = new File(appContext.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            return kept;
        }
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            try {
                String raw;
                while ((raw = reader.readLine()) != null) {
                    String line = normalize(raw);
                    if (line != null) {
                        kept.add(line);
                    }
                }
            } finally {
                reader.close();
            }
        } catch (Exception e) {
            return kept;
        }
        if (kept.size() > KEEP_LINES) {
            kept = new ArrayList<>(kept.subList(kept.size() - KEEP_LINES, kept.size()));
        }
        return kept;
    }

    private static String normalize(String raw) {
        if (raw.trim().isEmpty()) {
            return null;
        }
        Matcher matcher = OLD_TIME_PATTERN.matcher(raw);
        if (matcher.lookingAt()) {
            return new SimpleDateFormat("yyyy", Locale.US).format(new Date()) + "-" + matcher.group(1) + "-"
                    + matcher.group(2) + " " + matcher.group(3) + raw.substring(matcher.end());
        }
        return raw;
    }

    static void writeLines(Context context, List<String> lines) {
        StringBuilder builder = new StringBuilder();
        Iterator<String> iterator = lines.iterator();
        while (iterator.hasNext()) {
            builder.append(iterator.next()).append('\n');
        }
        try {
            FileOutputStream out = new FileOutputStream(new File(context.getFilesDir(), FILE_NAME), false);
            out.write(builder.toString().getBytes("UTF-8"));
            out.close();
            storedLines = lines.size();
        } catch (Exception e) {
        }
    }

    private static void appendRaw(Context context, String text) {
        try {
            FileOutputStream out = new FileOutputStream(new File(context.getFilesDir(), FILE_NAME), true);
            out.write(text.getBytes("UTF-8"));
            out.close();
        } catch (Exception e) {
        }
    }
}
