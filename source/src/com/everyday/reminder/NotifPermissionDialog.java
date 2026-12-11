package com.everyday.reminder;

import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.view.Window;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

final class NotifPermissionDialog {
    private static final float PAD_DP = 24.0f;
    private static final float GAP_DP = 12.0f;
    private static final float BODY_SIZE_SP = 16.0f;

    private NotifPermissionDialog() {
    }

    static Dialog show(final MainActivity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        int pad = Px.of(PAD_DP, density);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView body = new TextView(activity);
        body.setText(EverydayApp.s(R.string.str_33));
        body.setTextSize(BODY_SIZE_SP);
        body.setTextColor(ThemeController.isDark(activity) ? Palette.DARK_TEXT : Palette.LIGHT_TEXT);
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int ink = ThemeController.isDark(activity) ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.VERTICAL);
        List<Button> actionButtons = new ArrayList<>();

        if (NotifPermission.canRequest(activity)) {
            Button requestButton = MoreFeaturesButtons.bordered(activity, EverydayApp.s(R.string.str_35), ink, density);
            requestButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    NotifPermissionRequest.request(activity);
                }
            });
            addActionButton(actionRow, requestButton, density);
            actionButtons.add(requestButton);
        }

        Button settingsButton = MoreFeaturesButtons.bordered(activity, EverydayApp.s(R.string.str_36), ink, density);
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NotifSettings.open(activity);
            }
        });
        addActionButton(actionRow, settingsButton, density);
        actionButtons.add(settingsButton);

        Button leaveButton = MoreFeaturesButtons.bordered(activity, EverydayApp.s(R.string.str_34), ink, density);
        leaveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        activity.moveTaskToBack(true);
                    }
                }, Constants.SIM_HOME_DELAY_MS);
            }
        });
        addActionButton(actionRow, leaveButton, density);
        actionButtons.add(leaveButton);

        LinearLayout.LayoutParams actionLayout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionLayout.topMargin = Px.of(GAP_DP, density);
        root.addView(actionRow, actionLayout);

        Dialog dialog = DialogStyle.newPageDialog(activity, root);
        Window window = dialog.getWindow();
        window.setLayout(DialogStyle.fittedWidth(activity), ViewGroup.LayoutParams.WRAP_CONTENT);
        int fullWidth = MoreFeaturesDialog.contentWidth(activity);
        ButtonLabelFit.applyToEach(activity, actionButtons, fullWidths(actionButtons.size(), fullWidth));
        GradientDrawable surface = DialogStyle.roundedSurface(activity, ThemeController.isDark(activity) ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG);
        window.setBackgroundDrawable(surface);
        window.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        DialogStyle.moveToBackOnCancel(activity, dialog);
        dialog.show();
        window.setLayout(DialogStyle.fittedWidth(activity), ViewGroup.LayoutParams.WRAP_CONTENT);
        DialogStyle.dismissOnOutsideTouch(dialog, new Runnable() {
            @Override
            public void run() {
                activity.moveTaskToBack(true);
            }
        });
        DialogStyle.firstHint(activity, "notif", true);
        return dialog;
    }

    private static void addActionButton(LinearLayout row, Button button, float density) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (row.getChildCount() > 0) {
            layout.topMargin = Px.of(GAP_DP, density);
        }
        row.addView(button, layout);
    }

    private static int[] fullWidths(int count, int width) {
        int[] widths = new int[count];
        for (int index = 0; index < count; index++) {
            widths[index] = width;
        }
        return widths;
    }
}
