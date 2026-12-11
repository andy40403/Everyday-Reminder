package com.everyday.reminder;

import static com.everyday.reminder.MoreFeaturesButtons.*;
import static com.everyday.reminder.MoreFeaturesDialog.*;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 「更多功能」主頁面的版面：標題列、各列按鈕、回饋提示與關閉列。 */
final class MoreFeaturesLayout {
    private static final float PROMPT_SIZE_SP = 14.0f;
    static int headerSidePx;

    private MoreFeaturesLayout() {
    }

    static LinearLayout buildRoot(final MainActivity activity, final Dialog dialog, int textColor, final float density) {
        final LinearLayout root = newRoot(activity, density);
        Button version = buildHeader(activity, dialog, root, textColor, density);
        Button logButton = buildLogRow(activity, root, textColor, density);
        matchSizeTo(version, logButton);
        buildSettingRows(activity, root, textColor, density);
        buildFeedbackRows(activity, root, textColor, density);
        buildCloseRow(activity, root, dialog, textColor, density);
        return root;
    }

    static Button buildLogRow(final MainActivity activity, LinearLayout root, int textColor, float density) {
        LinearLayout.LayoutParams logGap = gapLayout(density, GAP_BUTTON_TOP_DP);
        Button logButton = bordered(activity, EverydayApp.s(R.string.str_42), textColor, density);
        applyIcon(activity, logButton, R.drawable.ic_more_log, textColor, density);
        logButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                LogDialog.show(activity);
            }
        });
        root.addView(logButton, logGap);
        return logButton;
    }

    static void buildSettingRows(final MainActivity activity, LinearLayout root, int textColor, float density) {
        LinearLayout.LayoutParams logGap = gapLayout(density, GAP_BUTTON_TOP_DP);
        LinearLayout.LayoutParams groupGap = gapLayout(density, GROUP_GAP_DP);
        root.addView(divider(activity, density), dividerLayout(density));
        final Button languageButton = bordered(activity, MoreFeaturesControls.languageLabel(activity), textColor, density);
        applyIcon(activity, languageButton, R.drawable.ic_more_language, textColor, density);
        languageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                MoreFeaturesControls.showLanguageMenu(activity, languageButton);
            }
        });
        root.addView(languageButton, logGap);
        final Button browserButton = bordered(activity, MoreFeaturesControls.browserLabel(activity), textColor, density);
        applyIcon(activity, browserButton, R.drawable.ic_more_browser, textColor, density);
        browserButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                MoreFeaturesControls.showBrowserMenu(activity, browserButton);
            }
        });
        root.addView(browserButton, groupGap);

        final Button themeButton = bordered(activity, MoreFeaturesControls.themeLabel(activity), textColor, density);

        applyIcon(activity, themeButton, R.drawable.ic_more_theme, textColor, density);
        themeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                MoreFeaturesControls.showThemeMenu(activity, themeButton);
            }
        });
        root.addView(themeButton, groupGap);

        final Button cornerButton = bordered(activity, MoreFeaturesControls.cornerLabel(activity), textColor, density);
        applyIcon(activity, cornerButton, R.drawable.ic_more_corner, textColor, density);
        cornerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                MoreFeaturesControls.showCornerMenu(activity, cornerButton);
            }
        });
        root.addView(cornerButton, groupGap);

        root.addView(divider(activity, density), dividerLayout(density));
    }

    static void buildFeedbackRows(final MainActivity activity, LinearLayout root, int textColor, float density) {
        LinearLayout.LayoutParams groupGap = gapLayout(density, GROUP_GAP_DP);
        TextView askFeedback = new TextView(activity);
        askFeedback.setTextSize(PROMPT_SIZE_SP);
        askFeedback.setTextColor(textColor);
        askFeedback.setGravity(android.view.Gravity.START);
        askFeedback.setText(FeedbackPrompt.lineFor(EverydayApp.s(R.string.str_feedback_ask),
                askFeedback.getPaint(), contentWidth(activity)));
        LinearLayout.LayoutParams askLayout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        askLayout.topMargin = Px.of(GROUP_GAP_DP, density);
        root.addView(askFeedback, askLayout);

        final Button feedbackButton = bordered(activity, EverydayApp.s(R.string.str_feedback_submit), textColor, density);
        applyIcon(activity, feedbackButton, R.drawable.ic_more_github, textColor, density);
        feedbackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                SiteLauncher.openUrl(activity, FEEDBACK_URL);
            }
        });
        TooltipHint.attach(feedbackButton, EverydayApp.s(R.string.str_feedback_tip));
        Button mailButton = bordered(activity, EverydayApp.s(R.string.str_email_button), textColor, density);
        applyIcon(activity, mailButton, R.drawable.ic_more_mail, textColor, density);
        mailButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                EmailChooser.show(activity);
            }
        });
        root.addView(feedbackButton, groupGap);
        root.addView(mailButton, groupGap);
    }

    static LinearLayout newRoot(Activity activity, float density) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(ORIENTATION_VERTICAL);
        int sidePadding = Px.of(PAD_SIDE_DP, density);
        root.setPadding(sidePadding, Px.of(PAD_TOP_DP, density), sidePadding, Px.of(PAD_BOTTOM_DP, density));
        root.setClipChildren(false);
        return root;
    }

    static LinearLayout.LayoutParams gapLayout(float density, float topDp) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        layout.topMargin = Px.of(topDp, density);
        return layout;
    }

    static Button buildHeader(final MainActivity activity, final Dialog dialog, LinearLayout root,
                              int textColor, final float density) {
        TextView title = new TextView(activity);
        title.setText(EverydayApp.s(R.string.str_43));
        title.setTextSize(TITLE_SIZE_SP);
        title.setTextColor(textColor);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(ORIENTATION_HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setClipChildren(false);
        header.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        Button version = bordered(activity, "", textColor, density);
        applyCenteredIcon(activity, version, R.drawable.ic_more_info, textColor, density);
        version.setGravity(android.view.Gravity.CENTER);
        version.setCompoundDrawablePadding(0);
        version.setMinWidth(0);
        version.setMinimumWidth(0);
        version.setStateListAnimator(null);
        version.setTag(MoreFeaturesSkin.VERSION_TAG);
        TooltipHint.attach(version, EverydayApp.s(R.string.str_tip_about));
        version.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (activity.aboutOpen) {
                    return;
                }
                Haptics.pulse(activity);
                Fireworks.burstAt(TooltipHint.downRawX(), TooltipHint.downRawY(), decorOf(dialog), density);
                AboutPanel.showPanel(activity, dialog);
            }
        });
        header.addView(version, headerButtonLayout(density));
        root.addView(header);
        return version;
    }

    static void buildCloseRow(final Activity activity, LinearLayout root, final Dialog dialog,
                              int textColor, final float density) {
        TextView close = new TextView(activity);
        close.setText(EverydayApp.s(R.string.str_44));
        close.setTextSize(CLOSE_SIZE_SP);
        close.setTextColor(textColor);
        close.setTypeface(null, android.graphics.Typeface.BOLD);
        close.setGravity(android.view.Gravity.END);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Haptics.pulse(activity);
                dialog.dismiss();
            }
        });
        LinearLayout closeRow = new LinearLayout(activity);
        closeRow.setGravity(android.view.Gravity.END);
        closeRow.setPadding(0, 0, Px.of(VERSION_SCALE_MARGIN_DP, density), 0);
        closeRow.addView(close, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams closeLayout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        closeLayout.topMargin = Px.of(GAP_BUTTON_TOP_DP, density);
        root.addView(closeRow, closeLayout);
    }

    static LinearLayout.LayoutParams headerButtonLayout(float density) {
        if (headerSidePx > 0) {
            return new LinearLayout.LayoutParams(headerSidePx, headerSidePx);
        }
        return versionLayout(density);
    }

    static LinearLayout.LayoutParams versionLayout(float density) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        return layout;
    }

    static void matchSizeTo(final Button button, final View source) {
        source.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int side = bottom - top;
                headerSidePx = side;
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) button.getLayoutParams();
                if (params.width == side && params.height == side) {
                    return;
                }
                params.width = side;
                params.height = side;
                button.setLayoutParams(params);
            }
        });
    }
}
