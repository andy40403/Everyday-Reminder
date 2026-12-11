package com.everyday.reminder;

final class LogLine {
    static final int MESSAGE_START = 21;
    private static final int TIME_START = 11;
    private static final String SEPARATOR = "  ";
    private static final int SEPARATOR_LENGTH = 2;

    private LogLine() {
    }

    static String message(String line) {
        LogEvent event = LogEvent.fromKey(tokenAt(line, MESSAGE_START));
        if (event == null) {
            return line.length() > MESSAGE_START ? line.substring(MESSAGE_START) : "";
        }
        return event.render(argumentOf(line));
    }

    static String copyText(String line) {
        String time = line.length() >= MESSAGE_START ? line.substring(TIME_START, MESSAGE_START) : line.substring(TIME_START);
        return time + message(line);
    }

    private static String argumentOf(String line) {
        int argumentStart = tokenEnd(line, MESSAGE_START) + SEPARATOR_LENGTH;
        return argumentStart < line.length() ? line.substring(argumentStart) : "";
    }

    private static String tokenAt(String line, int start) {
        if (start >= line.length()) {
            return "";
        }
        return line.substring(start, tokenEnd(line, start));
    }

    private static int tokenEnd(String line, int start) {
        int end = line.indexOf(SEPARATOR, start);
        return end < 0 ? line.length() : end;
    }
}
