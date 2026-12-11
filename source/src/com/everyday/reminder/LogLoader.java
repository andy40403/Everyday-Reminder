package com.everyday.reminder;

import android.app.Activity;
import java.util.List;

/** Reads the stored log and hands it to the renderer; used on open and after clearing. */
final class LogLoader implements Runnable {
    private final Activity activity;
    private final List<String> lines;
    private final LogContentRenderer renderer;

    LogLoader(Activity activity, List<String> lines, LogContentRenderer renderer) {
        this.activity = activity;
        this.lines = lines;
        this.renderer = renderer;
    }

    @Override
    public void run() {
        reload();
    }

    void reload() {
        LogStore.readAsync(activity, new LogStore.LogCallback() {
            @Override
            public void onLines(List<String> loaded) {
                replaceLines(loaded);
                renderer.render();
            }
        });
    }

    void loadThen(final Runnable present) {
        LogStore.readAsync(activity, new LogStore.LogCallback() {
            @Override
            public void onLines(List<String> loaded) {
                replaceLines(loaded);
                renderer.render();
                present.run();
            }
        });
    }

    private void replaceLines(List<String> loaded) {
        lines.clear();
        lines.addAll(loaded);
    }
}
