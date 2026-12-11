package com.everyday.reminder;

import android.content.Context;
import android.text.Layout;
import android.text.method.KeyListener;
import android.view.View;
import android.widget.EditText;

/** Configures the site address fields: wrapping, and whether an entry is a locked package name or an editable URL. */
final class UrlFields {
    private static final int URL_INPUT_TYPE = 17;
    private static final String PACKAGE_CLIP_LABEL = "package";

    private UrlFields() {
    }

    static void singleLine(EditText field) {
        field.setInputType(URL_INPUT_TYPE);
        field.setSingleLine(true);
        field.setHorizontallyScrolling(true);
        applyBreaks(field);
    }

    static void lockAsPackage(final Context context, EditText field, final int index) {
        field.setKeyListener(null);
        field.setTextIsSelectable(false);
        field.setFocusable(false);
        field.setFocusableInTouchMode(false);
        field.setShowSoftInputOnFocus(false);
        field.setLongClickable(true);
        field.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                String packageName = Core.prefs(context).getString(SiteStore.urlKey(index), "").trim();
                Feedback.copyText(context, PACKAGE_CLIP_LABEL, packageName, EverydayApp.s(R.string.str_57));
                return true;
            }
        });
    }

    static void unlock(EditText field, KeyListener originalKeyListener) {
        field.setKeyListener(originalKeyListener);
        field.setFocusable(true);
        field.setFocusableInTouchMode(true);
        field.setShowSoftInputOnFocus(true);
        field.setOnLongClickListener(null);
    }

    private static void applyBreaks(EditText field) {
        field.setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE);
        field.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
    }
}
