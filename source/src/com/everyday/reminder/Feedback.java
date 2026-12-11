package com.everyday.reminder;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.widget.Toast;

final class Feedback {
    private static Toast currentToast;

    private Feedback() {
    }

    static void toast(Context context, String str, int i) {
        cancelToasts();
        currentToast = Toast.makeText(context.getApplicationContext(), str, i);
        currentToast.show();
    }

    static void cancelToasts() {
        if (currentToast != null) {
            currentToast.cancel();
            currentToast = null;
        }
    }

    static void copyText(Context context, String str, String str2, String str3) {
        Context applicationContext = context.getApplicationContext();
        ((ClipboardManager) applicationContext.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText(str, str2));
        if (Build.VERSION.SDK_INT < 33) {
            toast(applicationContext, str3, 0);
        }
    }
}
