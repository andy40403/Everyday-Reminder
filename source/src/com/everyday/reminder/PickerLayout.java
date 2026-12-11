package com.everyday.reminder;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;

/** Creates the picker dialog's views and applies its window geometry. */
final class PickerLayout {
    private static final int TITLE_SIZE_SP = 18;
    private static final float DIALOG_HEIGHT_RATIO = 0.85f;
    private static final float HEADER_BOTTOM_DP = 8.0f;
    private static final float LOADING_BAR_HEIGHT_DP = 12.0f;
    private static final float LOADING_BAR_BOTTOM_DP = 12.0f;
    private static final float REFRESH_SIZE_DP = 40.0f;
    private static final float REFRESH_PADDING_DP = 6.0f;
    private static final int PROGRESS_MAX = 100;
    private static final int NO_TITLE_FEATURE = Window.FEATURE_NO_TITLE;

    private PickerLayout() {
    }

    static PickerViews build(Activity activity, PickerTheme theme) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(NO_TITLE_FEATURE);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.background);
        FrameLayout frame = new FrameLayout(activity);
        ListView listView = createListView(activity);
        ProgressBar centerSpinner = createCenterSpinner(activity, theme);
        ProgressBar loadingBar = createLoadingBar(activity, theme);
        frame.addView(listView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        frame.addView(centerSpinner, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        ImageView refreshIcon = createIcon(activity, theme, R.drawable.ic_refresh);
        ImageView trashIcon = createIcon(activity, theme, R.drawable.ic_delete);
        EditText searchField = createSearchField(activity, theme);
        root.addView(createHeader(activity, theme, trashIcon, refreshIcon));
        root.addView(searchField, searchParams(theme));
        root.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
        root.addView(loadingBar, loadingBarParams(theme));
        addFooter(activity, root, theme);
        dialog.setContentView(root);
        return new PickerViews(dialog, listView, centerSpinner, loadingBar, refreshIcon, trashIcon, searchField, new PickerSearch());
    }

    static void applyWindow(Activity activity, Dialog dialog) {
        Window window = dialog.getWindow();
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int height = Math.round(metrics.heightPixels * DIALOG_HEIGHT_RATIO);
        window.setLayout(DialogStyle.fittedWidth(activity), height);
        window.setGravity(Gravity.CENTER);
        window.setBackgroundDrawable(new ColorDrawable(0));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
    }

    private static ListView createListView(Activity activity) {
        ListView listView = new ListView(activity);
        listView.setDividerHeight(0);
        listView.setVisibility(View.GONE);
        return listView;
    }

    private static ProgressBar createCenterSpinner(Activity activity, PickerTheme theme) {
        ProgressBar spinner = new ProgressBar(activity);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(theme.ink));
        spinner.setIndeterminate(Motion.scale(activity) > 0f);
        return spinner;
    }

    private static ProgressBar createLoadingBar(Activity activity, PickerTheme theme) {
        ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(PROGRESS_MAX);
        bar.setProgress(0);
        bar.setVisibility(View.GONE);
        bar.setProgressTintList(ColorStateList.valueOf(theme.ink));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.track));
        return bar;
    }

    private static LinearLayout.LayoutParams loadingBarParams(PickerTheme theme) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Px.of(LOADING_BAR_HEIGHT_DP, theme.density));
        params.leftMargin = theme.pad;
        params.rightMargin = theme.pad;
        params.bottomMargin = Px.of(LOADING_BAR_BOTTOM_DP, theme.density);
        return params;
    }

    private static EditText createSearchField(Activity activity, PickerTheme theme) {
        EditText field = new EditText(activity);
        field.setSingleLine(true);
        field.setHint(EverydayApp.s(R.string.str_83));
        field.setTextColor(theme.ink);
        field.setHintTextColor(theme.hint);
        field.setPadding(0, field.getPaddingTop(), 0, field.getPaddingBottom());
        return field;
    }

    private static LinearLayout.LayoutParams searchParams(PickerTheme theme) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = theme.pad;
        params.rightMargin = theme.pad;
        return params;
    }

    private static ImageView createIcon(Activity activity, PickerTheme theme, int drawableRes) {
        ImageView icon = new ImageView(activity);
        icon.setImageResource(drawableRes);
        icon.setColorFilter(theme.iconInk, PorterDuff.Mode.SRC_IN);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = Px.of(REFRESH_PADDING_DP, theme.density);
        icon.setPadding(inset, inset, inset, inset);
        return icon;
    }

    private static LinearLayout createHeader(Activity activity, PickerTheme theme, ImageView trashIcon, ImageView refreshIcon) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.pad, theme.pad, theme.pad, Px.of(HEADER_BOTTOM_DP, theme.density));
        header.addView(AppPicker.text(activity, EverydayApp.s(R.string.str_05), TITLE_SIZE_SP, theme.ink, true),
                new LinearLayout.LayoutParams(0, -2, 1.0f));
        int iconSize = Px.of(REFRESH_SIZE_DP, theme.density);
        header.addView(trashIcon, new LinearLayout.LayoutParams(iconSize, iconSize));
        header.addView(refreshIcon, new LinearLayout.LayoutParams(iconSize, iconSize));
        return header;
    }

    private static void addFooter(final Activity activity, LinearLayout root, PickerTheme theme) {
    }

}
