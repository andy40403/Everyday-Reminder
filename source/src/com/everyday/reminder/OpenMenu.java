package com.everyday.reminder;

/** Keeps at most one three-dot menu open: claiming a new menu closes the one that is open. */
final class OpenMenu {
    interface Closer {
        void close();
    }

    private static final Closer NOTHING = new Closer() {
        @Override
        public void close() {
        }
    };
    private static Closer open = NOTHING;

    private OpenMenu() {
    }

    static void claim(Closer menu) {
        Closer previous = open;
        open = menu;
        previous.close();
    }

    static void release(Closer menu) {
        if (open == menu) {
            open = NOTHING;
        }
    }
}
