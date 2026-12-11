package com.everyday.reminder;

/** Converts a density-independent size into device pixels. */
final class Px {
    private Px() {
    }

    static int of(float dp, float density) {
        return Math.round(dp * density);
    }
}
