package com.everyday.reminder;

import android.animation.ObjectAnimator;
import android.os.Build;
import android.app.Dialog;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Toast;

final class SiteAdder {
    private static final long FADE_IN_MS = 1000L;
    private static final long SLIDE_MS = 750L;
    private static final long SHAKE_MS = 500L;
    private static final int SDK_SALUTE_EMOJI = 33;
    private static final long EGG_MS = 3000L;
    static final int HIDE_TAPS = 100;

    private SiteAdder() {
    }

    static void begin(MainActivity activity) {
        int next = SiteRoster.count(activity) + 1;
        SiteFields.openPicker(activity, next, new AddListener(activity));
    }

    private static boolean isAppAlreadyOnSite(MainActivity activity, String packageName) {
        int count = SiteRoster.count(activity);
        for (int site = 1; site <= count; site++) {
            if (Core.isApp(activity, site) && packageName.equals(Core.prefs(activity).getString(SiteStore.urlKey(site), ""))) {
                return true;
            }
        }
        return false;
    }

    static void onAddTapped(MainActivity activity) {
        if (android.os.SystemClock.elapsedRealtime() < activity.addLockedUntil) {
            return;
        }
        if (SiteRoster.count(activity) < SiteRoster.MAX_COUNT) {
            Haptics.pulse(activity);
            resetSoftLimitAtOrBelow(activity);
            if (needsSoftLimitConfirm(activity)) {
                confirmBeyondSoft(activity);
            } else {
                begin(activity);
            }
            return;
        }
        Haptics.pulse(activity);
        shake(activity.addSiteBar);
        activity.limitTapCount++;
        int taps = activity.limitTapCount;
        if (taps == HIDE_TAPS) {
            BottomBar.repaintAddRow(activity);
        }
        if (isEggTap(taps)) {
            showEgg(activity, limitMessage(activity, taps));
            return;
        }
        Feedback.toast(activity, limitMessage(activity, taps), Toast.LENGTH_SHORT);
    }

    private static void resetSoftLimitAtOrBelow(MainActivity activity) {
        if (SiteRoster.count(activity) > SiteRoster.SOFT_COUNT) {
            return;
        }
        if (Core.prefs(activity).getBoolean(Prefs.SOFT_LIMIT_CONFIRMED, false)) {
            Core.prefs(activity).edit().putBoolean(Prefs.SOFT_LIMIT_CONFIRMED, false).apply();
        }
    }

    private static boolean needsSoftLimitConfirm(MainActivity activity) {
        boolean beyondSoft = SiteRoster.count(activity) >= SiteRoster.SOFT_COUNT;
        return beyondSoft && !Core.prefs(activity).getBoolean(Prefs.SOFT_LIMIT_CONFIRMED, false);
    }

    private static void confirmBeyondSoft(final MainActivity activity) {
        ConfirmSiteLimitDialog.show(activity, new Runnable() {
            @Override
            public void run() {
                Core.prefs(activity).edit().putBoolean(Prefs.SOFT_LIMIT_CONFIRMED, true).apply();
                begin(activity);
            }
        });
    }

    private static boolean isEggTap(int taps) {
        return taps == 10 || taps == 20 || taps == 50 || taps == 67 || taps == 100;
    }

    private static void showEgg(final MainActivity activity, String message) {
        activity.addLockedUntil = android.os.SystemClock.elapsedRealtime() + EGG_MS;
        Feedback.toast(activity, message, Toast.LENGTH_LONG);
        activity.getWindow().getDecorView().postDelayed(new Runnable() {
            @Override
            public void run() {
                Feedback.cancelToasts();
            }
        }, EGG_MS);
    }

    private static String limitMessage(MainActivity activity, int taps) {
        if (taps == 100) {
            return EverydayApp.s(R.string.str_limit_1000);
        }
        if (taps == 67) {
            return EverydayApp.s(R.string.str_limit_67);
        }
        if (taps == 50) {
            return EverydayApp.s(R.string.str_limit_50);
        }
        if (taps == 20) {
            return EverydayApp.s(R.string.str_limit_20) + (Build.VERSION.SDK_INT >= SDK_SALUTE_EMOJI ? "🫡" : "😎");
        }
        if (taps == 10) {
            return EverydayApp.s(R.string.str_limit_10);
        }
        return EverydayApp.s(R.string.str_max_sites);
    }

    private static void shake(View bar) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(bar, View.TRANSLATION_X, 0f, 20f, -20f, 14f, -14f, 8f, -8f, 0f);
        animator.setDuration(Motion.duration(bar.getContext(), SHAKE_MS));
        animator.start();
    }

    static void centerIfEmpty(final MainActivity activity) {
        if (!activity.siteRows.isEmpty()) {
            return;
        }
        final View bar = activity.addSiteBar;
        bar.post(new Runnable() {
            @Override
            public void run() {
                bar.setTranslationY(centerOffset(activity, bar));
            }
        });
    }

    static void moveToCenterFrom(final MainActivity activity, final int fromTop) {
        final View bar = activity.addSiteBar;
        bar.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                bar.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                bar.setTranslationY(0f);
                int layoutTop = screenTop(bar);
                bar.setTranslationY(fromTop - layoutTop);
                bar.animate().translationY(centerOffset(activity, bar))
                        .setDuration(Motion.duration(bar.getContext(), SLIDE_MS)).start();
            }
        });
    }

    private static float centerOffset(MainActivity activity, View bar) {
        float listTop = screenTop(activity.scrollView);
        float listCenter = listTop + activity.scrollView.getHeight() / 2f;
        float barCenter = screenTop(bar) - bar.getTranslationY() + bar.getHeight() / 2f;
        return listCenter - barCenter;
    }

    private static int screenTop(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1];
    }

    static void keepAddRowVisible(final MainActivity activity) {
        final View bar = activity.addSiteBar;
        bar.post(new Runnable() {
            @Override
            public void run() {
                LogBodyAnimator.scrollBottomIntoView((android.widget.ScrollView) activity.scrollView, bar);
            }
        });
    }

    static void slideBackToBottom(MainActivity activity) {
        View bar = activity.addSiteBar;
        if (bar.getTranslationY() != 0f) {
            bar.animate().translationY(0f).setDuration(Motion.duration(bar.getContext(), SLIDE_MS)).start();
        }
    }

    static void addSite(MainActivity activity, int site, String packageName, String label) {
        SiteRoster.setCount(activity, site);
        View block = SiteRows.addRow(activity);
        SiteFields.bindRow(activity, site);
        if (packageName != null) {
            SitePickerListener writer = new SitePickerListener(activity);
            writer.applyApp(site, packageName, label);
        }
        InputFocus.applyImeActions(SiteViews.allEdits(activity));
        block.setAlpha(0f);
        block.animate().alpha(1f).setDuration(Motion.duration(block.getContext(), FADE_IN_MS)).start();
        SiteIcons.refreshSiteIfChanged(activity, site);
        slideBackToBottom(activity);
        keepAddRowVisible(activity);
        BottomBar.repaintAddRow(activity);
    }

    private static final class AddListener implements AppPicker.Listener {
        private final MainActivity activity;

        AddListener(MainActivity activity) {
            this.activity = activity;
        }

        @Override
        public void onApp(final int site, final String packageName, final String label, Dialog picker) {
            picker.dismiss();
            if (isAppAlreadyOnSite(activity, packageName)) {
                ConfirmOverwriteDialog.show(activity, EverydayApp.s(R.string.str_already_in_site),
                        EverydayApp.s(R.string.str_add_again), new Runnable() {
                            @Override
                            public void run() {
                                addSite(activity, site, packageName, label);
                            }
                        });
                return;
            }
            addSite(activity, site, packageName, label);
        }

        @Override
        public boolean addingNewSite() {
            return true;
        }

        @Override
        public void onNone(int site, Dialog picker) {
            picker.dismiss();
        }

        @Override
        public void onUrl(int site, Dialog picker) {
            picker.dismiss();
            addSite(activity, site, null, null);
        }

        @Override
        public void onDelete(int site, Dialog picker) {
            picker.dismiss();
        }
    }
}
