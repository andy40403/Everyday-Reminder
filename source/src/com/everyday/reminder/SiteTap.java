package com.everyday.reminder;

import android.view.View;
import android.widget.EditText;

/** Handles a tap on a site icon: vibrates, releases any focused address field, and opens the site's target. */
final class SiteTap {
    private SiteTap() {
    }

    static void openSite(MainActivity activity, int site) {
        Haptics.pulse(activity);
        View currentFocus = activity.getCurrentFocus();
        if (currentFocus instanceof EditText) {
            InputFocus.dropFocus(activity, currentFocus);
        }
        SiteLauncher.openTarget(activity, site);
    }
}
