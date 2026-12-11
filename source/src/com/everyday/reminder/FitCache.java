package com.everyday.reminder;

import java.util.HashMap;
import java.util.Map;

/** Remembers whether a title fitted on one line, keyed by everything that affects the measurement. */
final class FitCache {
    private static final int MAX_ENTRIES = 32;

    private final Map<String, Boolean> results = new HashMap<>();

    boolean contains(String key) {
        return this.results.containsKey(key);
    }

    boolean get(String key) {
        return this.results.get(key);
    }

    void remember(String key, boolean fits) {
        if (this.results.size() >= MAX_ENTRIES) {
            this.results.clear();
        }
        this.results.put(key, fits);
    }
}
