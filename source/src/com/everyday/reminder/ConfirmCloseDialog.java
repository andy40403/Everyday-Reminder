package com.everyday.reminder;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

final class ConfirmCloseDialog {

    private ConfirmCloseDialog() {
    }

    static void show(final MainActivity activity) {
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(EverydayApp.s(R.string.str_50))
                .setMessage(EverydayApp.s(R.string.str_close_hint))
                .setNegativeButton(EverydayApp.s(R.string.str_51), (DialogInterface.OnClickListener) null)
                .setPositiveButton(EverydayApp.s(R.string.str_52), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        dialogInterface.dismiss();
                        Core.closeReminders(activity);
                        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                activity.moveTaskToBack(true);
                            }
                        }, Constants.SIM_HOME_DELAY_MS);
                    }
                })
                .create();
        dialog.show();
        DialogStyle.alignToPage(activity, dialog);
        final TextView message = (TextView) dialog.findViewById(android.R.id.message);
        message.setPadding(message.getPaddingLeft(), message.getPaddingTop(), message.getPaddingRight(), 0);
        View contentPanel = (View) message.getParent().getParent();
        contentPanel.setMinimumHeight(0);
        message.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        DialogStyle.applyDark(activity, dialog);
        dialog.getButton(-1).setTextColor(ThemeController.isDark(activity) ? Palette.LINK_DARK : Palette.LINK_LIGHT);
        DialogStyle.dismissOnOutsideTouch(dialog);
        DialogStyle.firstHint(activity, "close", true);
    }
}
