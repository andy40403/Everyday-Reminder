package com.everyday.reminder;

import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;

/** Shows the tooltip for a site icon while it is pressed: a hint to fill in the address, or the icon's purpose once it has one. */
final class FaviconHints {
    private FaviconHints() {
    }

    static void attach(View icon, final EditText urlField) {
        icon.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(final View view, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    view.setTooltipText(textFor(urlField));
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    view.setTooltipText(null);
                    view.post(new Runnable() {
                        @Override
                        public void run() {
                            view.setTooltipText(textFor(urlField));
                        }
                    });
                }
                return false;
            }
        });
    }

    static String textFor(EditText urlField) {
        boolean empty = urlField.getText().toString().trim().isEmpty();
        return EverydayApp.s(empty ? R.string.str_81 : R.string.str_72);
    }
}
