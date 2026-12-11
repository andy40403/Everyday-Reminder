package com.everyday.reminder;

import android.graphics.Paint;

/** 「遇到問題？有建議？」提示的斷行：整句放得下就不換行，放不下才在第一個問號後換行。 */
final class FeedbackPrompt {
    private static final String BREAK = "\n";
    private static final String QUESTION_MARK = "?";
    private static final String FULL_WIDTH_QUESTION_MARK = "？";

    private FeedbackPrompt() {
    }

    static String lineFor(String text, Paint paint, int availableWidthPx) {
        if (paint.measureText(text) <= availableWidthPx) {
            return text;
        }
        int cut = firstQuestionMarkEnd(text);
        if (cut < 0 || cut >= text.length()) {
            return text;
        }
        return text.substring(0, cut) + BREAK + text.substring(cut).trim();
    }

    private static int firstQuestionMarkEnd(String text) {
        int ascii = text.indexOf(QUESTION_MARK);
        int fullWidth = text.indexOf(FULL_WIDTH_QUESTION_MARK);
        if (ascii < 0) {
            return fullWidth < 0 ? -1 : fullWidth + 1;
        }
        if (fullWidth < 0) {
            return ascii + 1;
        }
        return Math.min(ascii, fullWidth) + 1;
    }
}
