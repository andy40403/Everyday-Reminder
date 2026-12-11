package com.everyday.reminder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Owns the ordered list of site rows shown on the main screen. */
final class SiteList {
    private final List<SiteRow> rows = new ArrayList<SiteRow>();
    private final String[] shownKeys = new String[SiteRoster.MAX_COUNT + 1];

    SiteRow get(int index) {
        return rows.get(index);
    }

    int size() {
        return rows.size();
    }

    boolean isEmpty() {
        return rows.isEmpty();
    }

    void add(SiteRow row) {
        rows.add(row);
    }

    void clear() {
        rows.clear();
    }

    String shownKey(int site) {
        return shownKeys[site];
    }

    void setShownKey(int site, String key) {
        shownKeys[site] = key;
    }

    void clearShownKeys() {
        Arrays.fill(shownKeys, null);
    }
}
