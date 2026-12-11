package com.everyday.reminder;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

/** Binds one site input field to its stored value: saves edits, warns about invalid URLs, and handles the keyboard's done action. */
final class SiteInput {
    private static final long SYNC_DELAY_MS = 400L;
    private static final Handler SYNC_HANDLER = new Handler(Looper.getMainLooper());
    private static Runnable pendingSync;
    private static final String URL_KEY_PREFIX = "url";
    private static final String NEWLINE = "\n";
    private static final String CARRIAGE_RETURN = "\r";
    private static final String EMPTY = "";
    private static final String DOT = ".";

    private SiteInput() {
    }

    static void bind(final MainActivity activity, final EditText field, final String key, final int site) {
        field.setText(Core.prefs(activity).getString(key, EMPTY));
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!activity.suppressSave) {
                    saveEdit(activity, editable, key, site);
                }
            }
        });
        if (key.startsWith(URL_KEY_PREFIX)) {
            attachUrlCheck(field, activity, site);
        }
        field.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent event) {
                if (actionId != EditorInfo.IME_ACTION_DONE) {
                    return false;
                }
                InputFocus.dropFocus(activity, textView);
                return true;
            }
        });
    }

    private static void saveEdit(MainActivity activity, Editable editable, String key, int site) {
        String text = editable.toString();
        String singleLine = text.replace(NEWLINE, EMPTY).replace(CARRIAGE_RETURN, EMPTY);
        if (!singleLine.equals(text)) {
            editable.replace(0, editable.length(), singleLine);
            return;
        }
        Core.prefs(activity).edit().putString(key, text).apply();
        CompletionGate.markStartIfReady(activity);
        scheduleSync(activity.getApplicationContext(), site);
    }

    private static void scheduleSync(final Context context, final int site) {
        SYNC_HANDLER.removeCallbacks(pendingSync);
        pendingSync = new Runnable() {
            @Override
            public void run() {
                Core.syncSite(context, site);
            }
        };
        SYNC_HANDLER.postDelayed(pendingSync, SYNC_DELAY_MS);
    }

    private static void attachUrlCheck(EditText field, final MainActivity activity, final int site) {
        field.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    return;
                }
                String text = ((EditText) view).getText().toString().trim();
                if (DuplicateTargets.hasDuplicate(activity, site)) {
                    DuplicateTargets.warn(activity, site);
                } else if (!text.isEmpty() && !Core.isApp(activity, site) && !text.contains(DOT)) {
                    Feedback.toast(activity, EverydayApp.s(R.string.str_58), Toast.LENGTH_SHORT);
                }
            }
        });
    }
}
