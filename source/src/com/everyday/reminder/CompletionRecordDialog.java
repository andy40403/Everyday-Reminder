package com.everyday.reminder;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.PixelFormat;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** The completion record window: as wide as the more-features window, with equal margins on all four sides. */
final class CompletionRecordDialog {
    private static final float PAD_SIDE_DP = 24.0f;
    private static final float PAD_BOTTOM_DP = 16.0f;

    private CompletionRecordDialog() {
    }

    static void show(final MainActivity activity) {
        boolean dark = ThemeController.isDark(activity);
        int textColor = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        int background = dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG;
        float density = activity.getResources().getDisplayMetrics().density;
        int side = Px.of(PAD_SIDE_DP, density);
        final CompletionHeader header = new CompletionHeader(activity, textColor, density, side);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(header.row);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(side, 0, side, Px.of(PAD_BOTTOM_DP, density));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(root);
        dialog.getWindow().setBackgroundDrawable(DialogStyle.roundedSurface(activity, background));
        dialog.getWindow().setFormat(PixelFormat.TRANSLUCENT);
        dialog.getWindow().setLayout(DialogStyle.fittedWidth(activity), heightFor(activity));
        dialog.getWindow().setGravity(Gravity.CENTER);
        bindHeader(activity, header);
        header.foldIfTight(activity, side);
        dialog.show();
        DialogStyle.dismissOnOutsideTouch(dialog);
    }

    private static int heightFor(Activity activity) {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int margin = (metrics.widthPixels - DialogStyle.fittedWidth(activity)) / 2;
        return metrics.heightPixels - 2 * margin;
    }

    private static void bindHeader(final MainActivity activity, final CompletionHeader header) {
        header.refreshDownload(ViewMode.current(activity));
        header.eyeIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CompletionMenus.dismissedJustNow()) {
                    return;
                }
                CompletionMenus.showViewPicker(activity, header.eyeIcon, refreshAction(activity, header));
            }
        });
        final Runnable download = new Runnable() {
            @Override
            public void run() {
                if (ViewMode.current(activity).downloadable()) {
                    CompletionHintDialog.show(activity);
                }
            }
        };
        header.downloadIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                download.run();
            }
        });
        header.overflowIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CompletionMenus.dismissedJustNow()) {
                    return;
                }
                CompletionMenus.showOverflow(activity, header.overflowIcon, refreshAction(activity, header), download);
            }
        });
    }

    private static Runnable refreshAction(final MainActivity activity, final CompletionHeader header) {
        return new Runnable() {
            @Override
            public void run() {
                header.refreshDownload(ViewMode.current(activity));
            }
        };
    }
}
