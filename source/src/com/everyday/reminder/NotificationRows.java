package com.everyday.reminder;

import android.app.PendingIntent;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Paint;
import android.util.DisplayMetrics;
import android.widget.RemoteViews;

/** Builds the custom row layout of a site notification and decides between the one-line and two-line layout. */
final class NotificationRows {
    private static final float TITLE_TEXT_SP = 14.0f;
    private static final float CONTENT_HORIZONTAL_RESERVED_DP = 32.0f;
    private static final float ACTION_LABELS_RESERVED_DP = 48.0f;
    private static final float ICON_BLOCK_DP = 56.0f;
    private static final float GAP_DP = 8.0f;
    private static final int OPEN_TEXT_COLOR_DARK = -14776091;
    private static final int DONE_TEXT_COLOR_LIGHT = -14983648;
    private static final String SET_TEXT_COLOR_METHOD = "setTextColor";
    private static final FitCache FITS = new FitCache();

    private NotificationRows() {
    }

    static boolean fitsOneLine(Context context, String title) {
        String key = fitKey(context, title);
        return FITS.contains(key) ? FITS.get(key) : measureFitsOneLine(context, title);
    }

    private static String fitKey(Context context, String title) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return title + '|' + metrics.widthPixels + '|' + metrics.density + '|' + metrics.scaledDensity
                + '|' + EverydayApp.s(R.string.str_15) + '|' + EverydayApp.s(R.string.str_14);
    }

    private static boolean measureFitsOneLine(Context context, String title) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(metrics.scaledDensity * TITLE_TEXT_SP);
        float titleDp = paint.measureText(title) / metrics.density;
        float labelsDp = (paint.measureText(EverydayApp.s(R.string.str_15))
                + paint.measureText(EverydayApp.s(R.string.str_14))) / metrics.density;
        float availableDp = (metrics.widthPixels / metrics.density)
                - CONTENT_HORIZONTAL_RESERVED_DP
                - ICON_BLOCK_DP
                - (labelsDp + ACTION_LABELS_RESERVED_DP)
                - GAP_DP;
        return titleDp <= availableDp;
    }

    static RemoteViews createRow(Context context, String title, PendingIntent openIntent, PendingIntent doneIntent) {
        boolean fits = fitsOneLine(context, title);
        FITS.remember(fitKey(context, title), fits);
        int layoutId = fits ? R.layout.notification_row : R.layout.notification_row_two;
        RemoteViews views = new RemoteViews(context.getPackageName(), layoutId);
        views.setTextViewText(R.id.nt_title, title);
        boolean dark = isDark(context);
        views.setInt(R.id.nt_open, SET_TEXT_COLOR_METHOD, dark ? OPEN_TEXT_COLOR_DARK : Palette.LINK_LIGHT);
        views.setInt(R.id.nt_done, SET_TEXT_COLOR_METHOD, dark ? Palette.POSITIVE_DARK : DONE_TEXT_COLOR_LIGHT);
        views.setOnClickPendingIntent(R.id.nt_open, openIntent);
        views.setOnClickPendingIntent(R.id.nt_done, doneIntent);
        return views;
    }

    private static boolean isDark(Context context) {
        int nightMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }
}
