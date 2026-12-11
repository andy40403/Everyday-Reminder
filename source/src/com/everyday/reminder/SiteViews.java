package com.everyday.reminder;

import android.widget.EditText;
import android.widget.ImageView;

/** Flat views of every site row, in row order: title and URL fields, favicon and add-in icons. */
final class SiteViews {
    private SiteViews() {
    }

    static EditText[] allEdits(MainActivity activity) {
        int count = activity.siteRows.size();
        EditText[] edits = new EditText[count * 2];
        for (int index = 0; index < count; index++) {
            edits[index * 2] = activity.siteRows.get(index).title;
            edits[index * 2 + 1] = activity.siteRows.get(index).url;
        }
        return edits;
    }

    static ImageView[] allIcons(MainActivity activity) {
        int count = activity.siteRows.size();
        ImageView[] icons = new ImageView[count * 2];
        for (int index = 0; index < count; index++) {
            icons[index * 2] = activity.siteRows.get(index).favicon;
            icons[index * 2 + 1] = activity.siteRows.get(index).addin;
        }
        return icons;
    }

    static ImageView[] allAddins(MainActivity activity) {
        int count = activity.siteRows.size();
        ImageView[] addins = new ImageView[count];
        for (int index = 0; index < count; index++) {
            addins[index] = activity.siteRows.get(index).addin;
        }
        return addins;
    }
}
