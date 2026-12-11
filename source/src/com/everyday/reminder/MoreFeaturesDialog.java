package com.everyday.reminder;

import static com.everyday.reminder.MoreFeaturesButtons.*;
import static com.everyday.reminder.MoreFeaturesLayout.*;
import static com.everyday.reminder.MoreFeaturesTheme.*;
import android.app.Activity;
import android.app.Dialog;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ScrollView;

final class MoreFeaturesDialog {
    static final int ORIENTATION_HORIZONTAL = 0;
    static final int ORIENTATION_VERTICAL = 1;
    static final float PAD_SIDE_DP = 24.0f;
    static final float PAD_TOP_DP = 16.0f;
    static final float PAD_BOTTOM_DP = 12.0f;
    static final float TITLE_SIZE_SP = 22.0f;
    static final float VERSION_SIZE_SP = 16.0f;
    static final float CLOSE_SIZE_SP = 16.0f;
    static final float GAP_BUTTON_TOP_DP = 12.0f;
    static final float GROUP_GAP_DP = 6.0f;
    static final String GITHUB_URL = "https://github.com/andy40403/Everyday-Reminder";
    static final String FEEDBACK_URL = "https://github.com/andy40403/Everyday-Reminder/issues/new";
    static final float VERSION_SCALE_MARGIN_DP = 0.0f;

    private MoreFeaturesDialog() {
    }

    static void refreshLanguage(MainActivity activity) {
        if (activity.openMoreFeatures == null || !activity.openMoreFeatures.isShowing()) {
            return;
        }
        activity.aboutOpen = false;
        int[] colors = targetColors(activity);
        paint(activity, activity.openMoreFeatures, colors[0], colors[1]);
    }

    static void show(final MainActivity activity) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(android.content.DialogInterface closed) {
                activity.eggToken = new Object();
                activity.aboutOpen = false;
                AboutPanel.releaseBack(dialog);
                ButtonLabelFit.cancel();
                activity.openMoreFeatures = null;
            }
        });
        activity.openMoreFeatures = dialog;
        int[] colors = targetColors(activity);
        paint(activity, dialog, colors[0], colors[1]);
        storeColors(dialog, colors);
        dialog.show();
        DialogStyle.dismissOnOutsideTouch(dialog, new Runnable() {
            @Override
            public void run() {
                if (activity.aboutOpen) {
                    AboutPanel.backToMore(activity, dialog);
                } else {
                    dialog.dismiss();
                }
            }
        });
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            dialog.setOnKeyListener(new android.content.DialogInterface.OnKeyListener() {
                @Override
                public boolean onKey(android.content.DialogInterface closed, int keyCode, android.view.KeyEvent event) {
                    if (keyCode != android.view.KeyEvent.KEYCODE_BACK || event.getAction() != android.view.KeyEvent.ACTION_UP) {
                        return false;
                    }
                    if (!activity.aboutOpen) {
                        return false;
                    }
                    AboutPanel.backToMore(activity, dialog);
                    return true;
                }
            });
        }
        DialogStyle.firstHint(activity, "about", true);
    }










    static ViewGroup decorOf(Dialog dialog) {
        return (ViewGroup) dialog.getWindow().getDecorView();
    }






    static int measuredHeight(View root, int widthPx) {
        root.measure(View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.UNSPECIFIED);
        return root.getMeasuredHeight();
    }




    static ScrollView scrollable(View root) {
        ScrollView scroll = new ScrollView(root.getContext());
        scroll.setFillViewport(true);
        scroll.addView(root);
        return scroll;
    }

    static int contentWidth(Activity activity) {
        return DialogStyle.fittedWidth(activity) - 2 * Math.round(PAD_SIDE_DP * activity.getResources().getDisplayMetrics().density);
    }

    /** Repaints the open window with the current theme colors, without the color transition. */

    static void refit(MainActivity activity) {
        if (activity.openMoreFeatures != null) {
            ButtonLabelFit.apply(activity, activity.openMoreFeatures.getWindow().getDecorView());
        }
    }









    static String readVersionName(Activity activity) {
        try {
            return activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return EverydayApp.s(R.string.str_38);
        }
    }
}
