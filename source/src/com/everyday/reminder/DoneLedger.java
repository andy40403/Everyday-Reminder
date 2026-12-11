package com.everyday.reminder;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

final class DoneLedger {
    private static final String SEPARATOR = "\t";
    private static final int TYPE_PREFIX_LENGTH = 2;

    private DoneLedger() {
    }

    static boolean hasTarget(String ident) {
        return ident.length() > TYPE_PREFIX_LENGTH;
    }

    static boolean has(SharedPreferences prefs, String day, String ident) {
        if (!hasTarget(ident)) {
            return false;
        }
        return storedEntries(prefs).contains(day + SEPARATOR + ident);
    }

    static void add(Context context, String day, String ident) {
        if (!hasTarget(ident)) {
            return;
        }
        Set<String> entries = todayEntries(Core.prefs(context), day);
        entries.add(day + SEPARATOR + ident);
        save(context, entries);
    }

    static void remove(Context context, String day, String ident) {
        Set<String> entries = todayEntries(Core.prefs(context), day);
        entries.remove(day + SEPARATOR + ident);
        save(context, entries);
    }

    private static Set<String> storedEntries(SharedPreferences prefs) {
        return prefs.getStringSet(Prefs.DONE_LEDGER, Collections.<String>emptySet());
    }

    private static Set<String> todayEntries(SharedPreferences prefs, String day) {
        Set<String> kept = new HashSet<String>();
        for (String entry : storedEntries(prefs)) {
            if (entry.startsWith(day + SEPARATOR)) {
                kept.add(entry);
            }
        }
        return kept;
    }

    private static void save(Context context, Set<String> entries) {
        Core.prefs(context).edit().putStringSet(Prefs.DONE_LEDGER, entries).commit();
    }
}
