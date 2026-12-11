package com.everyday.reminder;

import android.app.AlertDialog;
import android.content.DialogInterface;

final class ConfirmOverwriteDialog {
    private ConfirmOverwriteDialog() {
    }

    static void show(final MainActivity activity, final Runnable onConfirm) {
        show(activity, EverydayApp.s(R.string.str_overwrite), EverydayApp.s(R.string.str_52), onConfirm);
    }

    static void show(final MainActivity activity, String message, String confirmLabel, final Runnable onConfirm) {
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setMessage(message)
                .setNegativeButton(EverydayApp.s(R.string.str_51), (DialogInterface.OnClickListener) null)
                .setPositiveButton(confirmLabel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        dialogInterface.dismiss();
                        onConfirm.run();
                    }
                })
                .create();
        dialog.show();
        DialogStyle.applyDark(activity, dialog);
        DialogStyle.dismissOnOutsideTouch(dialog);
    }
}
