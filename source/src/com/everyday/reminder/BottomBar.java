package com.everyday.reminder;

import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class BottomBar {
    private static final float ADD_BAR_PAD_DP = 12.0f;
    private static final float ADD_ICON_DP = 24.0f;
    private static final float ADD_GAP_DP = 8.0f;
    private static final float ADD_TOP_DP = 40.0f;
    private static final long FADE_IN_MS = 750L;
    private static final float ADD_TEXT_SP = 18.0f;
    private static final float ADD_STROKE_DP = 1.5f;

    private BottomBar() {
    }

    static void buildAddRow(MainActivity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        activity.addSiteBar = new LinearLayout(activity);
        activity.addSiteBar.setOrientation(LinearLayout.HORIZONTAL);
        activity.addSiteBar.setGravity(Gravity.CENTER);
        int pad = Px.of(ADD_BAR_PAD_DP, density);
        activity.addSiteBar.setPadding(pad, pad, pad, pad);
        ImageView icon = new ImageView(activity);
        icon.setImageResource(R.drawable.ic_add_fab);
        int iconSize = Px.of(ADD_ICON_DP, density);
        activity.addSiteBar.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        TextView label = new TextView(activity);
        label.setText(EverydayApp.s(R.string.str_76));
        label.setTextSize(ADD_TEXT_SP);
        label.setPadding(Px.of(ADD_GAP_DP, density), 0, 0, 0);
        activity.addSiteBar.addView(label);
        activity.addSiteBar.setClickable(true);
        activity.addSiteBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SiteAdder.onAddTapped(activity);
            }
        });
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        barParams.topMargin = Px.of(ADD_TOP_DP, density);
        ((android.view.ViewGroup) activity.root).addView(activity.addSiteBar, barParams);
        repaintAddRow(activity);
    }

    static void repaintAddRow(MainActivity activity) {
        if (activity.addSiteBar == null) {
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        boolean atLimit = SiteRoster.count(activity) >= SiteRoster.MAX_COUNT;
        if (atLimit && activity.limitTapCount >= SiteAdder.HIDE_TAPS) {
            activity.addSiteBar.setVisibility(View.GONE);
        } else if (activity.addSiteBar.getVisibility() != View.VISIBLE) {
            activity.addSiteBar.setVisibility(View.VISIBLE);
            activity.addSiteBar.setAlpha(0f);
            activity.addSiteBar.animate().alpha(1f)
                    .setDuration(Motion.duration(activity, FADE_IN_MS)).start();
        }
        int count = SiteRoster.count(activity);
        TooltipHint.attach(activity.addSiteBar, count == 0
                ? EverydayApp.s(R.string.str_first_site_tip)
                : EverydayApp.s(R.string.str_count_tip, count));
        int ink = atLimit ? Palette.GREY : (ThemeController.isDark(activity) ? Palette.DARK_TEXT : Palette.LIGHT_TEXT);
        android.graphics.drawable.GradientDrawable border = new android.graphics.drawable.GradientDrawable();
        border.setColor(0);
        border.setCornerRadius(CornerChoice.radiusPx(activity));
        border.setStroke(Px.of(ADD_STROKE_DP, density), Palette.GREY);
        activity.addSiteBar.setBackground(border);
        ((ImageView) activity.addSiteBar.getChildAt(0)).setColorFilter(ink);
        TextView label = (TextView) activity.addSiteBar.getChildAt(1);
        label.setText(EverydayApp.s(R.string.str_76));
        label.setTextColor(ink);
        CompletionButton.repaint(activity);
    }
}
