package com.everyday.reminder;

import android.content.Context;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

/** Handles the keyboard for the site fields: the action each field offers, whether a touch landed on a field, and releasing focus. */
final class InputFocus {
    private static final int LAST_FIELD_ACTION = EditorInfo.IME_ACTION_DONE;
    private static final int OTHER_FIELD_ACTION = EditorInfo.IME_ACTION_NEXT;
    private static final int NO_HIDE_FLAGS = 0;

    private InputFocus() {
    }

    static void applyImeActions(EditText[] fields) {
        int last = fields.length - 1;
        for (int index = 0; index < fields.length; index++) {
            fields[index].setImeOptions(index == last ? LAST_FIELD_ACTION : OTHER_FIELD_ACTION);
        }
    }

    static boolean isTouchOnField(EditText[] fields, MotionEvent event) {
        int rawX = (int) event.getRawX();
        int rawY = (int) event.getRawY();
        Rect bounds = new Rect();
        for (EditText field : fields) {
            if (field != null && field.getGlobalVisibleRect(bounds) && bounds.contains(rawX, rawY)) {
                return true;
            }
        }
        return false;
    }

    static void releaseFocus(View field, View root) {
        field.clearFocus();
        root.requestFocus();
        InputMethodManager manager = (InputMethodManager) field.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.hideSoftInputFromWindow(field.getWindowToken(), NO_HIDE_FLAGS);
        }
    }

    static void dropFocus(MainActivity activity, View field) {
        releaseFocus(field, activity.root);
        SiteIcons.refreshIconsIfChanged(activity);
    }

    static void handleTouch(MainActivity activity, MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_DOWN) {
            return;
        }
        View currentFocus = activity.getCurrentFocus();
        if ((currentFocus instanceof EditText) && !isTouchOnField(SiteViews.allEdits(activity), event)) {
            dropFocus(activity, currentFocus);
        }
    }
}
