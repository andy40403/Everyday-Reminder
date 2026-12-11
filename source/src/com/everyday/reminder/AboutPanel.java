package com.everyday.reminder;

import static com.everyday.reminder.MoreFeaturesButtons.*;
import static com.everyday.reminder.MoreFeaturesDialog.*;
import static com.everyday.reminder.MoreFeaturesLayout.*;
import static com.everyday.reminder.MoreFeaturesTheme.*;

import android.app.Dialog;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 「關於應用」面板：顯示版本與 GitHub 按鈕，並提供返回「更多功能」的動作。 */
final class AboutPanel {
    private AboutPanel() {
    }

    static void showPanel(final MainActivity activity, final Dialog dialog) {
        activity.aboutOpen = true;
        int[] colors = targetColors(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(ORIENTATION_VERTICAL);
        int sidePadding = Px.of(PAD_SIDE_DP, density);
        root.setPadding(sidePadding, Px.of(PAD_TOP_DP, density), sidePadding, Px.of(PAD_BOTTOM_DP, density));
        root.setClipChildren(false);
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(ORIENTATION_HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setClipChildren(false);
        TextView title = new TextView(activity);
        title.setText(EverydayApp.s(R.string.str_about_title));
        title.setTextSize(TITLE_SIZE_SP);
        title.setTextColor(colors[1]);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        Button version = bordered(activity, "", colors[1], density);
        applyCenteredIcon(activity, version, R.drawable.ic_about_settings, colors[1], density);
        version.setGravity(android.view.Gravity.CENTER);
        version.setCompoundDrawablePadding(0);
        version.setMinWidth(0);
        version.setMinimumWidth(0);
        version.setStateListAnimator(null);
        version.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                Fireworks.burstAt(TooltipHint.downRawX(), TooltipHint.downRawY(), decorOf(dialog), density);
                backToMore(activity, dialog);
            }
        });
        TooltipHint.attach(version, EverydayApp.s(R.string.str_tip_back));
        header.addView(version, headerButtonLayout(density));
        root.addView(header);
        TextView funLine = new TextView(activity);
        funLine.setText(EverydayApp.s(R.string.str_about_version, readVersionName(activity)));
        funLine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                VersionEgg.onTap(activity, decorOf(dialog), root, density, readVersionName(activity), funLine);
            }
        });
        funLine.setTextColor(colors[1]);
        funLine.setTextSize(VERSION_SIZE_SP);
        LinearLayout.LayoutParams funLayout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        funLayout.topMargin = Px.of(GAP_BUTTON_TOP_DP, density);
        root.addView(funLine, funLayout);
        root.addView(divider(activity, density), dividerLayout(density));
        Button githubButton = bordered(activity, EverydayApp.s(R.string.str_github_view), colors[1], density);
        applyIcon(activity, githubButton, R.drawable.ic_more_octocat, colors[1], density);
        githubButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                SiteLauncher.openUrl(activity, GITHUB_URL);
            }
        });
        LinearLayout.LayoutParams githubLayout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        githubLayout.topMargin = Px.of(GAP_BUTTON_TOP_DP, density);
        root.addView(githubButton, githubLayout);
        root.addView(new View(activity), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));
        LinearLayout footer = new LinearLayout(activity);
        footer.setGravity(android.view.Gravity.END);
        footer.setPadding(0, 0, Px.of(VERSION_SCALE_MARGIN_DP, density), 0);
        TextView back = new TextView(activity);
        back.setText(EverydayApp.s(R.string.str_about_back));
        back.setTextSize(CLOSE_SIZE_SP);
        back.setTextColor(colors[1]);
        back.setTypeface(null, android.graphics.Typeface.BOLD);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                backToMore(activity, dialog);
            }
        });
        footer.addView(back, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams footerLayout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        footerLayout.topMargin = Px.of(GAP_BUTTON_TOP_DP, density);
        root.addView(footer, footerLayout);
        root.setMinimumHeight(MoreHeightCache.read(activity));
        dialog.setContentView(scrollable(root));
        dialog.getWindow().setLayout(DialogStyle.fittedWidth(activity), LinearLayout.LayoutParams.WRAP_CONTENT);
        attachBack(activity, dialog);
    }

    static void backToMore(MainActivity activity, Dialog dialog) {
        activity.aboutOpen = false;
        releaseBack(dialog);
        int[] colors = targetColors(activity);
        paint(activity, dialog, colors[0], colors[1]);
    }

    static void attachBack(MainActivity activity, Dialog dialog) {
        if (predictiveBackSupported()) {
            AboutBackGesture.attach(activity, dialog);
        }
    }

    static void releaseBack(Dialog dialog) {
        if (predictiveBackSupported()) {
            AboutBackGesture.detach(dialog);
        }
    }

    private static boolean predictiveBackSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }
}
