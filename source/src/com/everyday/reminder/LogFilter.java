package com.everyday.reminder;

import java.util.List;

final class LogFilter {
    private static final int YEAR_LENGTH = 4;

    private LogFilter() {
    }

    static boolean spansYears(List<String> lines) {
        String first = "";
        for (String line : lines) {
            if (line.length() < YEAR_LENGTH) {
                continue;
            }
            String year = line.substring(0, YEAR_LENGTH);
            if (first.isEmpty()) {
                first = year;
            } else if (!first.equals(year)) {
                return true;
            }
        }
        return false;
    }
}
