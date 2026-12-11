package com.everyday.reminder;

import android.app.Activity;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/** The eye's view-mode list (closes on pick) and the three-dot menu that holds the same action and download. */
final class CompletionMenus {
    private static final float EDGE_MARGIN_DP = 8.0f;
    private static final float ANCHOR_GAP_DP = 2.0f;
    private static final float MENU_ELEVATION_DP = 8.0f;
    private static final float ROW_PAD_H_DP = 16.0f;
    private static final float ROW_PAD_V_DP = 12.0f;
    private static final float ROW_TEXT_SP = 15.0f;
    private static final float DISABLED_ALPHA = 0.4f;
    private static final long REOPEN_GUARD_MS = 300L;
    private static long dismissedAt;

    private CompletionMenus() {
    }

    static boolean dismissedJustNow() {
        return SystemClock.uptimeMillis() - dismissedAt < REOPEN_GUARD_MS;
    }

    static void showViewPicker(final MainActivity activity, final View anchor, final Runnable onChange) {
        final PopupWindow popup = new PopupWindow(activity);
        final OpenMenu.Closer closer = closerFor(popup);
        final ViewMode current = ViewMode.current(activity);
        final float density = activity.getResources().getDisplayMetrics().density;
        final int textColor = textColorFor(activity);
        LinearLayout menu = new LinearLayout(activity);
        menu.setOrientation(LinearLayout.VERTICAL);
        for (final ViewMode mode : ViewMode.values()) {
            TextView row = textRow(activity, labelFor(activity, mode, current), textColor, density);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ViewMode.choose(activity, mode);
                    popup.dismiss();
                    onChange.run();
                }
            });
            menu.addView(row);
        }
        show(activity, popup, closer, anchor, menu);
    }

    static void showOverflow(final MainActivity activity, final View anchor, final Runnable onChange,
                             final Runnable onDownload) {
        final PopupWindow popup = new PopupWindow(activity);
        final OpenMenu.Closer closer = closerFor(popup);
        final float density = activity.getResources().getDisplayMetrics().density;
        int textColor = textColorFor(activity);
        boolean downloadable = ViewMode.current(activity).downloadable();
        LinearLayout menu = new LinearLayout(activity);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.addView(LogOverflowMenu.buildRow(activity, popup, R.drawable.ic_completion_eye,
                R.string.str_completion_view_mode, textColor, density, new Runnable() {
                    @Override
                    public void run() {
                        showViewPicker(activity, anchor, onChange);
                    }
                }));
        LinearLayout downloadRow = LogOverflowMenu.buildRow(activity, popup, R.drawable.ic_completion_download,
                R.string.str_completion_download, textColor, density, onDownload);
        downloadRow.setEnabled(downloadable);
        downloadRow.setAlpha(downloadable ? 1f : DISABLED_ALPHA);
        menu.addView(downloadRow);
        show(activity, popup, closer, anchor, menu);
    }

    private static OpenMenu.Closer closerFor(final PopupWindow popup) {
        return new OpenMenu.Closer() {
            @Override
            public void close() {
                popup.dismiss();
            }
        };
    }

    private static int textColorFor(MainActivity activity) {
        return ThemeController.isDark(activity) ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
    }

    private static int backgroundFor(MainActivity activity) {
        return ThemeController.isDark(activity)
                ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG;
    }

    private static TextView textRow(Activity activity, String label, int textColor, float density) {
        TextView row = new TextView(activity);
        row.setText(label);
        row.setTextColor(textColor);
        row.setTextSize(ROW_TEXT_SP);
        int padH = Px.of(ROW_PAD_H_DP, density);
        int padV = Px.of(ROW_PAD_V_DP, density);
        row.setPadding(padH, padV, padH, padV);
        return row;
    }

    private static String labelFor(Activity activity, ViewMode mode, ViewMode current) {
        String label = EverydayApp.s(mode.labelRes());
        return mode == current ? label + " " + EverydayApp.s(R.string.str_completion_current) : label;
    }

    /** Places the menu under the anchor, pulled left so that its right edge stays inside the screen. */
    private static void show(MainActivity activity, PopupWindow popup, OpenMenu.Closer closer, View anchor,
                             View content) {
        float density = activity.getResources().getDisplayMetrics().density;
        popup.setContentView(content);
        popup.setFocusable(true);
        popup.setOutsideTouchable(true);
        popup.setBackgroundDrawable(LogOverflowMenu.surface(backgroundFor(activity), density));
        popup.setElevation(MENU_ELEVATION_DP * density);
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                OpenMenu.release(closer);
                dismissedAt = SystemClock.uptimeMillis();
            }
        });
        content.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int width = content.getMeasuredWidth();
        int[] origin = new int[2];
        anchor.getLocationOnScreen(origin);
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        int margin = Px.of(EDGE_MARGIN_DP, density);
        int left = Math.min(origin[0] + anchor.getWidth() - width, screenWidth - margin - width);
        int x = Math.max(margin, left);
        int glyphBottom = origin[1] + anchor.getHeight() - anchor.getPaddingBottom();
        int y = glyphBottom + Px.of(ANCHOR_GAP_DP, density);
        popup.setWidth(width);
        popup.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        OpenMenu.claim(closer);
        popup.showAtLocation(anchor, Gravity.TOP | Gravity.START, x, y);
    }
}
