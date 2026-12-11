package com.everyday.reminder;

import java.util.List;

/** Fills the settings submenu with the installed browsers and marks the one that is currently in use. */
final class BrowserMenu {
    static final int BROWSER_ID_BASE = 1000;
    private static final int GROUP_ID = 0;

    private BrowserMenu() {
    }

    static String[] packageNames(List<MainActivity.BrowserEntry> entries) {
        String[] packages = new String[entries.size()];
        for (int index = 0; index < entries.size(); index++) {
            packages[index] = entries.get(index).pkg;
        }
        return packages;
    }

}
