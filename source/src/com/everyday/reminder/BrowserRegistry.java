package com.everyday.reminder;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

/** Holds the installed browsers as menu entries, and tracks when that list has to be loaded again. */
final class BrowserRegistry {
    private List<MainActivity.BrowserEntry> entries = new ArrayList<>();
    private String[] packages = new String[0];
    private boolean built;
    private boolean stale = true;
    private long builtAt;

    boolean needsRebuild() {
        return this.stale || !this.built;
    }

    void rebuild(Context context) {
        this.entries = BrowserCatalog.load(context);
        syncPackages();
        this.built = true;
        this.stale = false;
        this.builtAt = System.currentTimeMillis();
    }

    void refreshIfChanged(Context context) {
        List<MainActivity.BrowserEntry> fresh = BrowserCatalog.load(context);
        String[] next = BrowserMenu.packageNames(fresh);
        if (!java.util.Arrays.equals(next, this.packages)) {
            this.entries = fresh;
            syncPackages();
        }
        this.built = true;
        this.stale = false;
        this.builtAt = System.currentTimeMillis();
    }

    void expireIfOlderThan(long nowMs, long ttlMs) {
        if (nowMs - this.builtAt > ttlMs) {
            this.stale = true;
        }
    }

    void syncPackages() {
        this.packages = BrowserMenu.packageNames(this.entries);
    }

    String[] packages() {
        return this.packages;
    }

    String labelAt(int index) {
        return this.entries.get(index).label;
    }

    List<MainActivity.BrowserEntry> entries() {
        return this.entries;
    }
}
