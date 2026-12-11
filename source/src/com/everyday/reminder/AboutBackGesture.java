package com.everyday.reminder;

import android.app.Dialog;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/** 關於頁的預測性返回：開啟時註冊返回回呼，返回時回到更多功能。僅 Android 13 以上呼叫。 */
final class AboutBackGesture {
    private static OnBackInvokedCallback registered;

    private AboutBackGesture() {
    }

    static void attach(final MainActivity activity, final Dialog dialog) {
        detach(dialog);
        registered = new OnBackInvokedCallback() {
            @Override
            public void onBackInvoked() {
                AboutPanel.backToMore(activity, dialog);
            }
        };
        dialog.getWindow().getOnBackInvokedDispatcher()
                .registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, registered);
    }

    static void detach(Dialog dialog) {
        if (registered == null || dialog.getWindow() == null) {
            return;
        }
        dialog.getWindow().getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(registered);
        registered = null;
    }
}
