package com.everyday.reminder;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.util.List;

/** Folds the log's three title icons into one overflow button when the title cannot stay on one line. */
final class LogOverflowMenu {
    private static final float ICON_PAD_DP = 6.0f;
    private static final float ROW_PAD_H_DP = 16.0f;
    private static final float ROW_PAD_V_DP = 12.0f;
    private static final float ROW_ICON_DP = 20.0f;
    private static final float ROW_GAP_DP = 12.0f;
    private static final float ROW_TEXT_SP = 15.0f;
    private static final float MENU_CORNER_DP = 8.0f;
    private static final float MENU_ELEVATION_DP = 8.0f;
    private static final float DISABLED_ALPHA = 0.4f;
    private static final int TITLE_ICON_COUNT = 4;
    private static final long REOPEN_GUARD_MS = 300L;
    private static long dismissedAt;

    /** Shared by the two armed rows so that only one of them can be waiting for a second tap. */
    private static final class ArmSlot {
        Runnable disarmCurrent;
    }

    static boolean dismissedJustNow() {
        return SystemClock.uptimeMillis() - dismissedAt < REOPEN_GUARD_MS;
    }

    private LogOverflowMenu() {
    }

    static ImageView createIcon(Activity activity, int textColor, int size) {
        ImageView icon = new ImageView(activity);
        icon.setImageResource(R.drawable.ic_more_v);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int pad = Math.round(ICON_PAD_DP * activity.getResources().getDisplayMetrics().density);
        icon.setPadding(pad, pad, pad, pad);
        icon.setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
        icon.setVisibility(View.GONE);
        return icon;
    }

    /** True when the title, with three icon slots reserved, fits on one line in the dialog's width. */
    static boolean titleFitsOneLine(Activity activity, TextView title, int padding, int iconSize) {
        int available = DialogStyle.fittedWidth(activity) - 2 * padding - TITLE_ICON_COUNT * iconSize;
        float needed = title.getPaint().measureText(title.getText().toString());
        return needed <= available;
    }

    static void collapse(View zoomIcon, View deleteIcon, View copyIcon, View overflowIcon) {
        zoomIcon.setVisibility(View.GONE);
        deleteIcon.setVisibility(View.GONE);
        copyIcon.setVisibility(View.GONE);
        overflowIcon.setVisibility(View.VISIBLE);
    }

    static void bind(final Activity activity, final ImageView overflowIcon, final List<String> lines,
            final int backgroundColor, final int textColor, final float density,
            final Runnable onSize, final Runnable onDelete, final Runnable onCopy) {
        overflowIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (dismissedJustNow() || LogTextSizePicker.dismissedJustNow()) {
                    return;
                }
                Haptics.pulse(activity);
                showMenu(activity, overflowIcon, lines, backgroundColor, textColor, density,
                        onSize, onDelete, onCopy);
            }
        });
    }

    private static void showMenu(Activity activity, ImageView anchor, List<String> lines,
            int backgroundColor, int textColor, float density,
            Runnable onSize, Runnable onDelete, Runnable onCopy) {
        final PopupWindow popup = new PopupWindow(activity);
        final OpenMenu.Closer closer = new OpenMenu.Closer() {
            @Override
            public void close() {
                popup.dismiss();
            }
        };
        boolean hasLines = !lines.isEmpty();
        LinearLayout menu = new LinearLayout(activity);
        menu.setOrientation(LinearLayout.VERTICAL);
        LinearLayout sizeRow = buildRow(activity, popup, R.drawable.ic_log_zoom,
                R.string.str_log_size, textColor, density, onSize);
        ArmSlot slot = new ArmSlot();
        LinearLayout clearRow = buildArmedRow(activity, popup, R.drawable.ic_log_delete,
                R.string.str_log_menu_clear, Palette.ALERT, textColor, density, onDelete, slot);
        LinearLayout copyRow = buildArmedRow(activity, popup, R.drawable.ic_copy,
                R.string.str_log_menu_copy, Palette.POSITIVE_DARK, textColor, density, onCopy, slot);
        clearRow.setEnabled(hasLines);
        clearRow.setAlpha(hasLines ? 1f : DISABLED_ALPHA);
        copyRow.setEnabled(hasLines);
        copyRow.setAlpha(hasLines ? 1f : DISABLED_ALPHA);
        menu.addView(sizeRow);
        menu.addView(clearRow);
        menu.addView(copyRow);
        popup.setContentView(menu);
        popup.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
        popup.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popup.setFocusable(true);
        popup.setOutsideTouchable(true);
        popup.setBackgroundDrawable(surface(backgroundColor, density));
        popup.setElevation(MENU_ELEVATION_DP * density);
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                OpenMenu.release(closer);
                dismissedAt = SystemClock.uptimeMillis();
            }
        });
        OpenMenu.claim(closer);
        popup.showAsDropDown(anchor, 0, 0, Gravity.END);
    }

    /** First tap arms the row (menu stays open, icon takes the armed colour); the second tap runs it and closes. */
    private static LinearLayout buildArmedRow(Activity activity, final PopupWindow popup, int iconRes, int labelRes,
            final int armColor, final int textColor, float density, final Runnable execute, final ArmSlot slot) {
        final LinearLayout row = buildRow(activity, popup, iconRes, labelRes, textColor, density, null);
        final ImageView icon = (ImageView) row.getChildAt(0);
        final Runnable disarm = new Runnable() {
            @Override
            public void run() {
                if (slot.disarmCurrent == this) {
                    slot.disarmCurrent = null;
                }
                row.setTag(null);
                icon.setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
            }
        };
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Boolean.TRUE.equals(row.getTag())) {
                    row.removeCallbacks(disarm);
                    popup.dismiss();
                    execute.run();
                    return;
                }
                if (slot.disarmCurrent != null && slot.disarmCurrent != disarm) {
                    slot.disarmCurrent.run();
                }
                slot.disarmCurrent = disarm;
                row.setTag(Boolean.TRUE);
                icon.setColorFilter(armColor, PorterDuff.Mode.SRC_IN);
                execute.run();
                row.removeCallbacks(disarm);
                row.postDelayed(disarm, Constants.FALLBACK_SHOW_MS);
            }
        });
        return row;
    }

    static LinearLayout buildRow(Activity activity, final PopupWindow popup, int iconRes, int labelRes,
            int textColor, float density, final Runnable action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = Px.of(ROW_PAD_H_DP, density);
        int padV = Px.of(ROW_PAD_V_DP, density);
        row.setPadding(padH, padV, padH, padV);
        ImageView icon = new ImageView(activity);
        icon.setImageResource(iconRes);
        icon.setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
        int iconSize = Px.of(ROW_ICON_DP, density);
        row.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        TextView label = new TextView(activity);
        label.setText(EverydayApp.s(labelRes));
        label.setTextColor(textColor);
        label.setTextSize(ROW_TEXT_SP);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMarginStart(Px.of(ROW_GAP_DP, density));
        row.addView(label, labelParams);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popup.dismiss();
                action.run();
            }
        });
        return row;
    }

    static GradientDrawable surface(int backgroundColor, float density) {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(backgroundColor);
        surface.setCornerRadius(MENU_CORNER_DP * density);
        return surface;
    }
}
