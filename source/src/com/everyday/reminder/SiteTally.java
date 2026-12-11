package com.everyday.reminder;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

/** Owns one forced icon refresh: counts the site icon results and gives up after a timeout. */
final class SiteTally {
    private static final long TIMEOUT_MS = 30000L;
    private static final int FIRST_SITE = 1;

    private final Activity activity;
    private final IconTally tally = new IconTally();
    private final Runnable timeout = new Runnable() {
        @Override
        public void run() {
            onTimeout();
        }
    };

    SiteTally(Activity activity) {
        this.activity = activity;
    }

    void begin() {
        begin(pendingCount(this.activity));
    }

    void begin(int expected) {
        this.tally.begin(expected);
        if (this.tally.isActive()) {
            this.activity.getWindow().getDecorView().postDelayed(this.timeout, TIMEOUT_MS);
        }
    }

    void record(boolean ok) {
        this.tally.record(ok);
        if (this.tally.isFinished()) {
            finish();
        }
    }

    private void onTimeout() {
        boolean nothingReturned = this.tally.isActive() && this.tally.receivedNothing();
        finish();
        if (nothingReturned) {
            Toast.makeText(this.activity.getApplicationContext(),
                    EverydayApp.s(R.string.str_network_check), Toast.LENGTH_SHORT).show();
        }
    }

    private void finish() {
        if (this.tally.isActive()) {
            this.tally.close();
            this.activity.getWindow().getDecorView().removeCallbacks(this.timeout);
        }
    }

    private static int pendingCount(Context context) {
        int count = 0;
        for (int site = FIRST_SITE; site <= SiteRoster.count(context); site++) {
            if (Core.isApp(context, site) || !Core.prefs(context).getString(SiteStore.urlKey(site), "").trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }
}
