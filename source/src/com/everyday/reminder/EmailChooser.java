package com.everyday.reminder;

import android.text.TextUtils;
import android.util.TypedValue;
import android.widget.Toast;
import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

final class EmailChooser {
    static final String ADDRESS = "j3384sae@gmail.com";
    private static final String MAILTO_PREFIX = "mailto:";
    private static final String WEB_MAIL_URL = "https://mail.google.com/mail/mu/mp/#co";
    private static final String WEB_OUTLOOK_URL = "https://outlook.live.com/mail/inbox/compose/new";
    private static final float TITLE_SIZE_SP = 22.0f;
    private static final float PAD_DP = 24.0f;
    private static final float GAP_DP = 12.0f;
    private static final float ICON_SIZE_DP = 26.0f;
    private static final float ICON_GAP_DP = 8.0f;
    private static final long COPIED_LABEL_MS = 1500L;
    private static final int MARQUEE_FOREVER = -1;
    private static final float MAX_HEIGHT_RATIO = 0.85f;

    private EmailChooser() {
    }

    static void show(final MainActivity activity) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        float density = activity.getResources().getDisplayMetrics().density;
        int[] colors = MoreFeaturesTheme.targetColors(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Px.of(PAD_DP, density);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(colors[0]);

        TextView title = new TextView(activity);
        title.setText(EverydayApp.s(R.string.str_email_title));
        title.setTextSize(TITLE_SIZE_SP);
        title.setTextColor(colors[1]);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        List<ResolveInfo> mailApps = mailApps(activity);
        if (mailApps.isEmpty()) {
            TextView none = new TextView(activity);
            none.setText(EverydayApp.s(R.string.str_email_none));
            none.setTextColor(colors[1]);
            root.addView(none, gapLayout(density));
        }
        for (int index = 0; index < mailApps.size(); index++) {
            final ResolveInfo app = mailApps.get(index);
            Button button = MoreFeaturesButtons.bordered(activity,
                    app.loadLabel(activity.getPackageManager()).toString(), colors[1], density);
            setMailIcon(activity, button, app, density);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openMailApp(activity, app);
                    dialog.dismiss();
                }
            });
            root.addView(button, index == 0 ? gapLayout(density) : groupGapLayout(density));
        }

        Button web = MoreFeaturesButtons.bordered(activity,
                EverydayApp.s(R.string.str_email_open_web), colors[1], density);
        web.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SiteLauncher.openUrl(activity, WEB_MAIL_URL);
                dialog.dismiss();
            }
        });
        MoreFeaturesButtons.applyBrandIcon(activity, web, R.drawable.brand_gmail, density);
        TooltipHint.attach(web, "mail.google.com");

        Button copy = MoreFeaturesButtons.bordered(activity,
                EverydayApp.s(R.string.str_email_copy), colors[1], density);
        copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Feedback.copyText(activity, ADDRESS, ADDRESS, EverydayApp.s(R.string.str_email_copied));
                Haptics.pulse(activity);
                showCopiedLabel(copy);
            }
        });
        MoreFeaturesButtons.applyIcon(activity, copy, R.drawable.ic_copy, colors[1], density);
        TooltipHint.attach(copy, ADDRESS);

        startMarquee(copy);
        root.addView(MoreFeaturesButtons.divider(activity, density), MoreFeaturesButtons.dividerLayout(density));
        root.addView(copy, fullWidthGapLayout(density));
        root.addView(hintView(activity, copy, colors[1]), gapLayout(density));
        root.addView(web, gapLayout(density));

        Button outlook = MoreFeaturesButtons.bordered(activity,
                EverydayApp.s(R.string.str_email_open_outlook), colors[1], density);
        MoreFeaturesButtons.applyBrandIcon(activity, outlook, R.drawable.brand_outlook, density);
        TooltipHint.attach(outlook, "outlook.live.com");
        outlook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SiteLauncher.openUrl(activity, WEB_OUTLOOK_URL);
                dialog.dismiss();
            }
        });
        root.addView(outlook, groupGapLayout(density));
        MoreFeaturesLayout.buildCloseRow(activity, root, dialog, colors[1], density);
        dialog.setContentView(MoreFeaturesDialog.scrollable(root));
        final View fitRoot = root;
        root.post(new Runnable() {
            @Override
            public void run() {
                OneLineFit.applyTo(fitRoot, activity.getResources().getDisplayMetrics().density);
            }
        });
        int width = DialogStyle.fittedWidth(activity);
        int height = Math.min(MoreFeaturesDialog.measuredHeight(root, width), maxHeight(activity));
        dialog.getWindow().setLayout(width, height);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(colors[0]));
        dialog.show();
    }

    private static LinearLayout.LayoutParams gapLayout(float density) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        layout.topMargin = Px.of(GAP_DP, density);
        return layout;
    }

    private static void showCopiedLabel(final Button copy) {
        final String idleLabel = EverydayApp.s(R.string.str_email_copy);
        copy.setText(EverydayApp.s(R.string.str_email_copied_label));
        copy.postDelayed(new Runnable() {
            @Override
            public void run() {
                copy.setText(idleLabel);
            }
        }, COPIED_LABEL_MS);
    }

    private static void setMailIcon(Activity activity, Button button, ResolveInfo app, float density) {
        android.graphics.drawable.Drawable icon = app.loadIcon(activity.getPackageManager());
        int size = Px.of(ICON_SIZE_DP, density);
        icon.setBounds(0, 0, size, size);
        button.setCompoundDrawables(icon, null, null, null);
        button.setCompoundDrawablePadding(Px.of(ICON_GAP_DP, density));
    }

    private static int maxHeight(Activity activity) {
        int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
        return Math.round(screenHeight * MAX_HEIGHT_RATIO);
    }

    private static LinearLayout.LayoutParams groupGapLayout(float density) {
        LinearLayout.LayoutParams layout = gapLayout(density);
        layout.topMargin = Px.of(MoreFeaturesDialog.GROUP_GAP_DP, density);
        return layout;
    }

    private static LinearLayout.LayoutParams fullWidthGapLayout(float density) {
        LinearLayout.LayoutParams layout = gapLayout(density);
        layout.width = LinearLayout.LayoutParams.MATCH_PARENT;
        return layout;
    }

    private static void startMarquee(Button button) {
        button.setSingleLine(true);
        button.setHorizontallyScrolling(true);
        button.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        button.setMarqueeRepeatLimit(MARQUEE_FOREVER);
        button.setSelected(true);
    }

    private static TextView hintView(Activity activity, Button sizeSource, int color) {
        TextView hint = new TextView(activity);
        hint.setText(EverydayApp.s(R.string.str_email_or_browser));
        hint.setTextSize(TypedValue.COMPLEX_UNIT_PX, sizeSource.getTextSize());
        hint.setTextColor(color);
        return hint;
    }

    private static List<ResolveInfo> mailApps(Activity activity) {
        Intent probe = new Intent(Intent.ACTION_SENDTO, Uri.parse(MAILTO_PREFIX + ADDRESS));
        return activity.getPackageManager().queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY);
    }

    private static void openMailApp(Activity activity, ResolveInfo app) {
        Intent mail = new Intent(Intent.ACTION_SENDTO, Uri.parse(MAILTO_PREFIX + ADDRESS));
        mail.setClassName(app.activityInfo.packageName, app.activityInfo.name);
        try {
            activity.startActivity(mail);
        } catch (ActivityNotFoundException e) {
            Feedback.toast(activity, EverydayApp.s(R.string.str_email_none), Toast.LENGTH_SHORT);
        }
    }
}
