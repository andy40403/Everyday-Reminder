package com.everyday.reminder;

/** Counts how many site icon downloads are still pending after a forced refresh, and how many of them succeeded. */
final class IconTally {
    private boolean active;
    private int succeeded;
    private int pending;
    private int total;

    void begin(int expected) {
        this.pending = expected;
        this.total = expected;
        this.succeeded = 0;
        this.active = expected > 0;
    }

    void record(boolean ok) {
        if (!this.active) {
            return;
        }
        if (ok) {
            this.succeeded++;
        }
        this.pending--;
    }

    void close() {
        this.active = false;
    }

    boolean receivedNothing() {
        return this.pending == this.total;
    }

    boolean isActive() {
        return this.active;
    }

    boolean isFinished() {
        return this.active && this.pending <= 0;
    }


}
