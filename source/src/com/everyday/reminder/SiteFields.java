package com.everyday.reminder;

import android.view.View;
import android.widget.EditText;

final class SiteFields {
    private SiteFields() {
    }

    static void bindRow(final MainActivity activity, final int site) {
        SiteRow row = activity.siteRows.get(site - 1);
        row.title.setSaveEnabled(false);
        row.url.setSaveEnabled(false);
        SiteInput.bind(activity, row.title, SiteStore.titleKey(site), site);
        SiteInput.bind(activity, row.url, SiteStore.urlKey(site), site);
        UrlFields.singleLine(row.url);
        FaviconHints.attach(row.favicon, row.url);
        TooltipHint.attach(row.addin, EverydayApp.s(R.string.str_71));
        row.favicon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SiteTap.openSite(activity, site);
            }
        });
        row.addin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                openPicker(activity, site);
            }
        });
        applyUrlDisplay(activity, site);
    }

    static void applyUrlDisplay(MainActivity activity, final int i) {
        EditText editText = activity.siteRows.get(i - 1).url;
        boolean isApp = Core.isApp(activity, i);
        String string = Core.prefs(activity).getString(SiteStore.urlKey(i), "");
        if (isApp && !Core.prefs(activity).getBoolean(Prefs.SHOW_PKG, true)) {
            string = Core.labelFor(activity, string);
        }
        activity.suppressSave = true;
        editText.setText(string);
        activity.suppressSave = false;
        if (isApp) {
            UrlFields.lockAsPackage(activity, editText, i);
        } else {
            UrlFields.unlock(editText, activity.origKey);
        }
    }

    static void openPicker(MainActivity activity, int i) {
        openPicker(activity, i, new SitePickerListener(activity));
    }

    static void openPicker(MainActivity activity, int i, AppPicker.Listener listener) {
        AppPicker.show(activity, i, Core.isApp(activity, i), listener);
    }

    static EditText titleFieldFor(MainActivity activity, int site) {
        return activity.siteRows.get(site - 1).title;
    }
}
