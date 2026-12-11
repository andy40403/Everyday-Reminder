package com.everyday.reminder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Holds the full app list and the current query, and answers which entries match the query. */
final class PickerSearch {
    private List<AppPicker.Entry> all = new ArrayList<>();
    private String query = "";

    void replaceAll(List<AppPicker.Entry> entries) {
        this.all = new ArrayList<>(entries);
    }

    void changeQuery(String text) {
        this.query = text.trim().toLowerCase(Locale.ROOT);
    }

    List<AppPicker.Entry> visible() {
        List<AppPicker.Entry> matches = new ArrayList<>();
        for (AppPicker.Entry entry : this.all) {
            if (matches(entry)) {
                matches.add(entry);
            }
        }
        return matches;
    }

    private boolean matches(AppPicker.Entry entry) {
        if (this.query.isEmpty()) {
            return true;
        }
        return contains(entry.label);
    }

    private boolean contains(String value) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(this.query);
    }
}
