package com.everyday.reminder;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

final class PickerAdapter {
    private static final float ICON_SIZE_DP = 36.0f;
    private static final float LABEL_SIZE_SP = 16.0f;
    private static final float HEADER_PAD_DP = 12.0f;
    private static final float SEPARATOR_PAD_DP = 8.0f;
    private static final float ROW_PAD_DP = 10.0f;
    private static final float LABEL_GAP_DP = 12.0f;

    private static final float HEADER_GAP_DP = 8.0f;

    private PickerAdapter() {
    }

    static BaseAdapter create(final Activity activity, final List<AppPicker.Entry> entries, final int textColor,
                              final int padSide, final float density, final boolean wasApp,
                              final boolean urlCurrent, final String currentPkg) {
        final int headerCount = wasApp ? 3 : 2;
        final String currentSuffix = EverydayApp.s(R.string.str_75);
        return new BaseAdapter() {
            @Override
            public int getCount() {
                return entries.size() + headerCount + 1;
            }

            @Override
            public Object getItem(int position) {
                return position <= headerCount ? null : entries.get(position - headerCount - 1);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public boolean isEnabled(int position) {
                if (position == headerCount) {
                    return false;
                }
                return position <= headerCount || entries.get(position - headerCount - 1).pkg != null;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (position < headerCount) {
                    return headerView(activity, position, entries, wasApp, urlCurrent, currentSuffix, textColor, padSide, density, currentPkg);
                }
                if (position == headerCount) {
                    return separatorView(activity, padSide, density);
                }
                AppPicker.Entry entry = entries.get(position - headerCount - 1);
                if (entry.pkg == null) {
                    return separatorView(activity, padSide, density);
                }
                View row = convertView != null && convertView.getTag() instanceof Holder
                        ? convertView : entryRow(activity, textColor, padSide, density);
                Holder holder = (Holder) row.getTag();
                holder.icon.setImageDrawable(AppPicker.iconFor(activity, activity.getPackageManager(), entry.pkg));
                holder.label.setText(entry.label + (entry.pkg.equals(currentPkg) ? currentSuffix : ""));
                return row;
            }
        };
    }

    private static View headerView(Activity activity, int position, List<AppPicker.Entry> entries, boolean wasApp,
                                   boolean urlCurrent, String currentSuffix, int textColor, int padSide, float density,
                                   String currentPkg) {
        String text;
        if (position == 0) {
            text = EverydayApp.s(R.string.str_09) + (urlCurrent ? currentSuffix : "");
        } else if (position == 1) {
            text = EverydayApp.s(R.string.str_10);
        } else {
            text = labelOf(entries, currentPkg) + currentSuffix;
        }
        TextView view = AppPicker.text(activity, text, LABEL_SIZE_SP, textColor, false);
        int padVertical = Px.of(HEADER_PAD_DP, density);
        if (position == 2 && currentPkg != null) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            android.widget.ImageView icon = new android.widget.ImageView(activity);
            icon.setImageDrawable(AppPicker.iconFor(activity, activity.getPackageManager(), currentPkg));
            int iconSize = Px.of(ICON_SIZE_DP, density);
            row.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
            view.setPadding(Px.of(HEADER_GAP_DP, density), 0, 0, 0);
            row.addView(view);
            row.setPadding(padSide, padVertical, padSide, padVertical);
            return row;
        }
        view.setPadding(padSide, padVertical, padSide, padVertical);
        return view;
    }

    private static View separatorView(Activity activity, int padSide, float density) {
        View line = new View(activity);
        line.setBackgroundColor(Palette.GREY);
        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        int padVertical = Px.of(SEPARATOR_PAD_DP, density);
        wrapper.setPadding(padSide, padVertical, padSide, padVertical);
        wrapper.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(density))));
        return wrapper;
    }

    private static View entryRow(Activity activity, int textColor, int padSide, float density) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padVertical = Px.of(ROW_PAD_DP, density);
        row.setPadding(padSide, padVertical, padSide, padVertical);
        ImageView icon = new ImageView(activity);
        int iconSize = Px.of(ICON_SIZE_DP, density);
        row.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        TextView label = AppPicker.text(activity, "", LABEL_SIZE_SP, textColor, false);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        labelParams.leftMargin = Px.of(LABEL_GAP_DP, density);
        row.addView(label, labelParams);
        row.setTag(new Holder(icon, label));
        return row;
    }

    private static String labelOf(List<AppPicker.Entry> entries, String pkg) {
        for (AppPicker.Entry entry : entries) {
            if (pkg.equals(entry.pkg)) {
                return entry.label;
            }
        }
        return pkg;
    }

    private static final class Holder {
        final ImageView icon;
        final TextView label;

        Holder(ImageView icon, TextView label) {
            this.icon = icon;
            this.label = label;
        }
    }
}
