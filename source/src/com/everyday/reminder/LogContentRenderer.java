package com.everyday.reminder;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.PorterDuff;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

/** Draws the log entries (or the empty message) into the dialog and keeps the action icons in step with them. */
final class LogContentRenderer implements Runnable {
    private final Activity activity;
    private final LinearLayout content;
    private final ScrollView scroll;
    private final FrameLayout holder;
    private final Dialog dialog;
    private final List<String> lines;
    private final int textColor;
    private final int backgroundColor;
    private final float density;
    private final ImageView deleteIcon;
    private final ImageView copyIcon;

    LogContentRenderer(Activity activity, LinearLayout content, ScrollView scroll, FrameLayout holder,
                       Dialog dialog, List<String> lines, int textColor, int backgroundColor, float density,
                       ImageView deleteIcon, ImageView copyIcon) {
        this.activity = activity;
        this.content = content;
        this.scroll = scroll;
        this.holder = holder;
        this.dialog = dialog;
        this.lines = lines;
        this.textColor = textColor;
        this.backgroundColor = backgroundColor;
        this.density = density;
        this.deleteIcon = deleteIcon;
        this.copyIcon = copyIcon;
    }

    @Override
    public void run() {
        render();
    }

    void render() {
        content.removeAllViews();
        boolean hasLines = !lines.isEmpty();
        if (hasLines) {
            LogDays.build(activity, content, lines, textColor, backgroundColor, density, scroll);
        } else {
            addEmptyMessage();
        }
        holder.setLayoutParams(hasLines
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LogDialog.fitHeightToContent(activity, dialog, lines);
        deleteIcon.setEnabled(hasLines);
        copyIcon.setEnabled(hasLines);
        deleteIcon.setColorFilter(hasLines ? textColor : Palette.GREY, PorterDuff.Mode.SRC_IN);
        copyIcon.setColorFilter(hasLines ? textColor : Palette.GREY, PorterDuff.Mode.SRC_IN);
        scroll.post(new Runnable() {
            @Override
            public void run() {
                scroll.fullScroll(LogDialog.FOCUS_DOWN);
            }
        });
    }

    private void addEmptyMessage() {
        TextView empty = new TextView(activity);
        empty.setText(EverydayApp.s(R.string.str_46));
        empty.setTextSize(LogDialog.EMPTY_TEXT_SIZE_SP);
        empty.setTextColor(textColor);
        empty.setGravity(android.view.Gravity.CENTER);
        int pad = Px.of(LogDialog.EMPTY_PAD_DP, density);
        empty.setPadding(pad, pad, pad, pad);
        content.addView(empty, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
