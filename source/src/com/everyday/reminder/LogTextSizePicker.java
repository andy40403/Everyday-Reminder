package com.everyday.reminder;

import android.app.Activity;
import android.os.SystemClock;
import android.widget.PopupWindow;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListPopupWindow;
import android.widget.TextView;

/** Dropdown for the log text size. Stays open after a pick; only an outside tap or back closes it. */
final class LogTextSizePicker {
    private static final float WIDTH_DP = 180.0f;
    private static final long REOPEN_GUARD_MS = 300L;
    private static long dismissedAt;

    static boolean dismissedJustNow() {
        return SystemClock.uptimeMillis() - dismissedAt < REOPEN_GUARD_MS;
    }

    private LogTextSizePicker() {
    }

    static void show(final Activity activity, View anchor, final int textColor, final float density,
                     final Runnable onChange) {
        final ListPopupWindow popup = new ListPopupWindow(activity);
        final OpenMenu.Closer closer = new OpenMenu.Closer() {
            @Override
            public void close() {
                popup.dismiss();
            }
        };
        final ArrayAdapter<String> adapter = adapterFor(activity, textColor);
        popup.setAnchorView(anchor);
        popup.setWidth(Px.of(WIDTH_DP, density));
        popup.setAdapter(adapter);
        popup.setBackgroundDrawable(DialogStyle.roundedSurface(activity, ThemeController.isDark(activity)
                ? ThemeController.darkBackground(activity) : Palette.LIGHT_DIALOG_BG));
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                OpenMenu.release(closer);
                dismissedAt = SystemClock.uptimeMillis();
            }
        });
        refill(activity, adapter);
        popup.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                LogTextScale.setLevel(activity, position);
                refill(activity, adapter);
                onChange.run();
            }
        });
        OpenMenu.claim(closer);
        popup.show();
    }

    private static ArrayAdapter<String> adapterFor(final Activity activity, final int textColor) {
        return new ArrayAdapter<String>(activity, android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView text = (TextView) super.getView(position, convertView, parent);
                text.setTextColor(textColor);
                return text;
            }
        };
    }

    private static void refill(Activity activity, ArrayAdapter<String> adapter) {
        int current = LogTextScale.level(activity);
        adapter.clear();
        for (int level = 0; level < LogTextScale.LEVEL_COUNT; level++) {
            String label = EverydayApp.s(LogTextScale.labelRes(level));
            if (level == current) {
                label = label + EverydayApp.s(R.string.str_current);
            }
            adapter.add(label);
        }
    }
}
