package com.everyday.reminder;

import android.app.AlertDialog;
import android.content.DialogInterface;

/** Asks for confirmation before adding a site once the list is past the soft limit. */
final class ConfirmSiteLimitDialog {
    private static final String SAMSUNG = "samsung";
    private static final int SAMSUNG_NOTE_MIN_SDK = 34;
    private ConfirmSiteLimitDialog() {
    }

    static void show(final MainActivity activity, final Runnable onConfirm) {
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(EverydayApp.s(R.string.str_site_limit_title))
                .setMessage(message())
                .setNegativeButton(EverydayApp.s(R.string.str_51), (DialogInterface.OnClickListener) null)
                .setPositiveButton(EverydayApp.s(R.string.str_52), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        dialogInterface.dismiss();
                        onConfirm.run();
                    }
                })
                .create();
        dialog.show();
        DialogStyle.alignToPage(activity, dialog);
        DialogStyle.applyDark(activity, dialog);
        DialogStyle.dismissOnOutsideTouch(dialog);
    }

    private static String message() {
        String body = String.format(EverydayApp.s(R.string.str_site_limit_msg), SiteRoster.SOFT_COUNT, SiteRoster.MAX_COUNT);
        if (isSamsungAndroid14OrNewer()) {
            return body + "\n" + EverydayApp.s(R.string.str_site_limit_samsung);
        }
        return body;
    }

    private static boolean isSamsungAndroid14OrNewer() {
        return SAMSUNG.equalsIgnoreCase(android.os.Build.MANUFACTURER)
                && android.os.Build.VERSION.SDK_INT >= SAMSUNG_NOTE_MIN_SDK;
    }
}
