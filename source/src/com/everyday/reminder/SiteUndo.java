package com.everyday.reminder;

import android.view.Choreographer;
import android.os.SystemClock;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Remembers a site's state before a target change and offers a five-second undo bar at the bottom of the screen. */
final class SiteUndo {
    private static final float UNDO_ELEVATION_DP = 8.0f;
    private static final long WINDOW_MS = 10000L;
    private static final int PROGRESS_MAX = 10000;
    private static final int BAR_PAD_V_DP = 12;
    private static final int BAR_PAD_H_DP = 28;
    private static final int PROGRESS_HEIGHT_DP = 3;
    private static final int FIRST_SITE = 1;
    private static final int BAR_ROW_INDEX = 1;
    private static final int HINT_INDEX = 0;
    private static final int UNDO_INDEX = 1;
    private static final long SLIDE_OUT_MS = 220L;

    private final MainActivity activity;
    private int site;
    private String savedUrl = "";
    private boolean savedApp;
    private boolean savedNotify;
    private String savedTitle = "";
    private LinearLayout bar;
    private Runnable restoreAction;
    private String pendingTip;
    private enum HintState { UNDO, ASK, PENDING }
    private HintState hintState = HintState.UNDO;
    private long elapsedBeforePause;
    private long resumedAt;
    private boolean holding;
    private final Choreographer.FrameCallback frame = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            tickOnce();
        }
    };

    SiteUndo(MainActivity activity) {
        this.activity = activity;
    }

    void capture(int site) {
        SharedPreferences prefs = Core.prefs(activity);
        this.site = site;
        this.savedUrl = prefs.getString(SiteStore.urlKey(site), "");
        this.savedApp = prefs.getBoolean(SiteStore.appKey(site), false);
        this.savedNotify = SiteStore.notifyOn(activity, site);
        this.savedTitle = prefs.getString(SiteStore.titleKey(site), "");
    }

    void offer() {
        hide();
        float density = activity.getResources().getDisplayMetrics().density;
        String tip = this.pendingTip != null ? this.pendingTip
                : nameFor(activity, savedTitle, savedUrl, savedApp);
        this.pendingTip = null;
        bar = buildBar(density, tip);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        ((FrameLayout) activity.frameView).addView(bar, params);
        bar.bringToFront();
        bar.setElevation(activity.getResources().getDisplayMetrics().density * UNDO_ELEVATION_DP);
        startCountdown();
        final LinearLayout shown = bar;
        shown.post(new Runnable() {
            @Override
            public void run() {
                reservePaddingFor(shown.getHeight());
            }
        });
    }

    private void reservePaddingFor(int bottom) {
        View scroll = activity.scrollView;
        scroll.setPadding(scroll.getPaddingLeft(), scroll.getPaddingTop(), scroll.getPaddingRight(), bottom);
    }

    void setPendingTip(String tip) {
        this.pendingTip = tip;
    }

    static String nameFor(Context context, String title, String url, boolean app) {
        String trimmedTitle = title.trim();
        if (!trimmedTitle.isEmpty()) {
            return trimmedTitle;
        }
        String trimmedUrl = url.trim();
        if (trimmedUrl.isEmpty()) {
            return "";
        }
        if (app) {
            return appLabel(context, trimmedUrl);
        }
        Uri uri = Uri.parse(trimmedUrl.contains("://") ? trimmedUrl : "https://" + trimmedUrl);
        String host = uri.getHost();
        return host != null && !host.isEmpty() ? host : trimmedUrl;
    }

    private static String appLabel(Context context, String packageName) {
        PackageManager packages = context.getPackageManager();
        try {
            return packages.getApplicationLabel(packages.getApplicationInfo(packageName, 0)).toString();
        } catch (PackageManager.NameNotFoundException error) {
            return packageName;
        }
    }

    void offerDeletion(int deletedSite, Runnable restore) {
        offer();
        this.site = deletedSite;
        this.restoreAction = restore;
    }

    void restore() {
        final LinearLayout shown = bar;
        Choreographer.getInstance().removeFrameCallback(frame);
        bar = null;
        Runnable action = this.restoreAction;
        this.restoreAction = null;
        if (action != null) {
            action.run();
        } else {
            revertSite();
        }
        slideOut(shown);
        SiteReveal.reveal(activity, site);
    }

    private void slideOut(final LinearLayout shown) {
        if (shown == null) {
            return;
        }
        reservePaddingFor(0);
        float distance = shown.getHeight();
        shown.animate()
                .translationY(distance)
                .setDuration(Motion.duration(activity, SLIDE_OUT_MS))
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (shown.getParent() != null) {
                            ((android.view.ViewGroup) shown.getParent()).removeView(shown);
                        }
                    }
                });
    }

    private void revertSite() {
        Core.prefs(activity).edit()
                .putString(SiteStore.urlKey(site), savedUrl)
                .putBoolean(SiteStore.appKey(site), savedApp)
                .putBoolean(SiteStore.notifyKey(site), savedNotify)
                .putString(SiteStore.titleKey(site), savedTitle)
                .commit();
        activity.suppressSave = true;
        SiteFields.titleFieldFor(activity, site).setText(savedTitle);
        activity.suppressSave = false;
        SiteFields.applyUrlDisplay(activity, site);
        SiteIcons.refreshSiteIfChanged(activity, site);
        Core.syncSite(activity, site);
    }

    private void hide() {
        this.restoreAction = null;
        reservePaddingFor(0);
        Choreographer.getInstance().removeFrameCallback(frame);
        if (bar != null) {
            ((FrameLayout) activity.frameView).removeView(bar);
            bar = null;
        }
    }

    private void startCountdown() {
        elapsedBeforePause = 0L;
        holding = false;
        resumedAt = SystemClock.elapsedRealtime();
        Choreographer.getInstance().postFrameCallback(frame);
    }

    private void tickOnce() {
        if (bar == null) {
            return;
        }
        long elapsed = elapsedMs();
        ProgressBar progress = (ProgressBar) bar.findViewWithTag(ProgressBar.class);
        if (elapsed >= WINDOW_MS) {
            hide();
            return;
        }
        progress.setProgress((int) (PROGRESS_MAX - elapsed));
        Choreographer.getInstance().postFrameCallback(frame);
    }

    private long elapsedMs() {
        if (holding) {
            return elapsedBeforePause;
        }
        return elapsedBeforePause + SystemClock.elapsedRealtime() - resumedAt;
    }

    private void pauseCountdown() {
        elapsedBeforePause = elapsedMs();
        holding = true;
    }

    private void resumeCountdown() {
        holding = false;
        resumedAt = SystemClock.elapsedRealtime();
    }

    private void setHintState(HintState state) {
        hintState = state;
        applyHintText();
    }

    private void applyHintText() {
        if (bar == null) {
            return;
        }
        TextView hint = (TextView) ((LinearLayout) bar.getChildAt(BAR_ROW_INDEX)).getChildAt(HINT_INDEX);
        hint.setText(hintText(hintState));
    }

    private String hintText(HintState state) {
        switch (state) {
            case ASK:
                return EverydayApp.s(R.string.str_undo_ask);
            case PENDING:
                return EverydayApp.s(R.string.str_undo_pending);
            default:
                return EverydayApp.s(R.string.str_undo_hint);
        }
    }

    void refreshText() {
        if (bar == null) {
            return;
        }
        applyHintText();
        LinearLayout row = (LinearLayout) bar.getChildAt(BAR_ROW_INDEX);
        ((TextView) row.getChildAt(UNDO_INDEX)).setText(EverydayApp.s(R.string.str_undo));
    }

    void paint(int background, int ink) {
        if (bar == null) {
            return;
        }
        bar.setBackgroundColor(background);
        LinearLayout row = (LinearLayout) bar.getChildAt(BAR_ROW_INDEX);
        ((TextView) row.getChildAt(HINT_INDEX)).setTextColor(ink);
        ((TextView) row.getChildAt(UNDO_INDEX)).setTextColor(ink);
        ProgressBar progress = (ProgressBar) bar.findViewWithTag(ProgressBar.class);
        progress.setProgressTintList(ColorStateList.valueOf(ink));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(background));
    }

    private LinearLayout buildBar(float density, String tip) {
        boolean dark = ThemeController.isDark(activity);
        int background = dark ? ThemeController.darkBackground(activity) : Palette.LIGHT_BG;
        int ink = dark ? Palette.DARK_TEXT : Palette.LIGHT_TEXT;
        int padH = Px.of(BAR_PAD_H_DP, density);
        int padV = Px.of(BAR_PAD_V_DP, density);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(padH, padV, padH, padV);

        TextView hint = new TextView(activity);
        hintState = HintState.UNDO;
        hint.setText(hintText(hintState));
        hint.setTextColor(ink);
        hint.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(hint, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView undo = new TextView(activity);
        if (!tip.isEmpty()) {
            TooltipHint.attach(undo, tip);
        }
        undo.setText(EverydayApp.s(R.string.str_undo));
        undo.setTextColor(ink);
        undo.setTypeface(null, Typeface.BOLD);
        undo.setPadding(0, 0, 0, 0);
        undo.setMinWidth(0);
        undo.setMinHeight(0);
        undo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Fireworks.burstAt(TooltipHint.downRawX(), TooltipHint.downRawY(), (android.view.ViewGroup) activity.getWindow().getDecorView(), activity.getResources().getDisplayMetrics().density);
                Fireworks.pulse(undo);
                restore();
            }
        });
        undo.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                pauseCountdown();
                setHintState(HintState.ASK);
                return true;
            }
        });
        undo.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getActionMasked();
                if (hintState == HintState.ASK
                        && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
                    resumeCountdown();
                    setHintState(HintState.PENDING);
                }
                return false;
            }
        });
        row.addView(undo);

        ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setTag(ProgressBar.class);
        progress.setMax(PROGRESS_MAX);
        progress.setProgress(PROGRESS_MAX);
        progress.setProgressTintList(ColorStateList.valueOf(ink));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(background));

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        View hairline = new View(activity);
        hairline.setBackgroundColor(Palette.GREY);
        root.addView(hairline, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(density))));
        root.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(progress, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Px.of(PROGRESS_HEIGHT_DP, density)));
        return root;
    }
}
