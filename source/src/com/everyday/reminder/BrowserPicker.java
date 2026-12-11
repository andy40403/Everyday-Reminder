package com.everyday.reminder;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.os.SystemClock;
import android.widget.ListPopupWindow;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

final class BrowserPicker {
    private static final float ROW_PAD_DP = 12.0f;
    private static final float ICON_DP = 32.0f;
    private static final float GAP_DP = 12.0f;
    private static final float TEXT_SP = 16.0f;
    private static final int SYSTEM_POSITION = 0;

    private BrowserPicker() {
    }

    static void show(final MainActivity activity, final Button anchor) {
        if (activity.browsers.needsRebuild()) {
            activity.browsers.rebuild(activity);
        }
        activity.browsers.syncPackages();
        final List<Drawable> icons = new ArrayList<Drawable>();
        final List<String> labels = new ArrayList<String>();
        icons.add(BrowserResolver.systemDefaultIcon(activity));
        labels.add(EverydayApp.s(R.string.str_browser_none));
        for (MainActivity.BrowserEntry entry : activity.browsers.entries()) {
            icons.add(entry.icon);
            labels.add(entry.label);
        }
        boolean dark = ThemeController.isDark(activity);
        final int ink = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        final ListPopupWindow popup = new ListPopupWindow(activity);
        popup.setModal(true);
        RowAdapter adapter = new RowAdapter(activity, icons, labels, ink);
        popup.setAnchorView(anchor);
        popup.setAdapter(adapter);
        popup.setWidth(Math.min(widestRow(adapter), DialogStyle.fittedWidth(activity)));
        popup.setBackgroundDrawable(new ColorDrawable(dark ? ThemeController.darkBackground(activity)
                : Palette.LIGHT_DIALOG_BG));
        popup.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position == SYSTEM_POSITION) {
                    Core.prefs(activity).edit().putString(Prefs.BROWSER, BrowserResolver.SYSTEM_CHOICE).apply();
                } else {
                    MenuCommands.selectBrowser(activity, position - 1);
                }
                anchor.setText(MoreFeaturesControls.browserLabel(activity));
                MoreFeaturesDialog.refit(activity);
                popup.dismiss();
            }
        });
        popup.show();
    }

    private static int widestRow(RowAdapter adapter) {
        int widest = 0;
        for (int position = 0; position < adapter.getCount(); position++) {
            View row = adapter.getView(position, null, null);
            row.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            widest = Math.max(widest, row.getMeasuredWidth());
        }
        return widest;
    }

    private static final class RowAdapter extends BaseAdapter {
        private final Activity activity;
        private final List<Drawable> icons;
        private final List<String> labels;
        private final int ink;

        RowAdapter(Activity activity, List<Drawable> icons, List<String> labels, int ink) {
            this.activity = activity;
            this.icons = icons;
            this.labels = labels;
            this.ink = ink;
        }

        @Override
        public int getCount() {
            return labels.size();
        }

        @Override
        public Object getItem(int position) {
            return labels.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            float density = activity.getResources().getDisplayMetrics().density;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int pad = Px.of(ROW_PAD_DP, density);
            row.setPadding(pad, pad, pad, pad);
            ImageView icon = new ImageView(activity);
            icon.setImageDrawable(icons.get(position));
            int size = Px.of(ICON_DP, density);
            row.addView(icon, new LinearLayout.LayoutParams(size, size));
            TextView label = new TextView(activity);
            label.setText(labels.get(position));
            label.setTextColor(ink);
            label.setTextSize(TEXT_SP);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            textParams.leftMargin = Px.of(GAP_DP, density);
            row.addView(label, textParams);
            return row;
        }
    }
}
