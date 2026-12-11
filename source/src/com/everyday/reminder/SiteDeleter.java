package com.everyday.reminder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.View;
import android.view.ViewTreeObserver;

final class SiteDeleter {
    private static final long FADE_OUT_MS = 750L;
    private static final long SLIDE_MS = 500L;

    private SiteDeleter() {
    }

    static void begin(final MainActivity activity, final int site) {
        Feedback.cancelToasts();
        Notifier.cancelSite(activity, site);
        final DeletedSite deleted = DeletedSite.capture(activity, site);
        final SiteRow row = activity.siteRows.get(site - 1);
        lock(row);
        row.statusLabel = EverydayApp.s(R.string.str_deleting);
        activity.invalidateOptionsMenu();
        row.block.animate().alpha(0f).setDuration(Motion.duration(row.block.getContext(), FADE_OUT_MS)).setListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                finish(activity, site, row);
            }
        }).start();
        if (deleted.url.trim().isEmpty() && deleted.title.trim().isEmpty()) {
            return;
        }
        activity.siteUndo.setPendingTip(SiteUndo.nameFor(activity, deleted.title, deleted.url, deleted.app));
        activity.siteUndo.offerDeletion(site, new Runnable() {
            @Override
            public void run() {
                if (row.deleteFinished) {
                    restoreAfterFinish(activity, deleted);
                } else {
                    restoreDuringFade(activity, site, row);
                }
            }
        });
    }

    private static void finish(MainActivity activity, int site, SiteRow row) {
        row.deleteFinished = true;
        row.statusLabel = EverydayApp.s(R.string.str_deleted);
        activity.invalidateOptionsMenu();
        if (activity.optionsMenuOpen) {
            activity.closeOptionsMenu();
        }
        if (activity.optionsMenuOpen) {
            row.statusLabel = null;
            row.statusDisabled = true;
            activity.invalidateOptionsMenu();
        }
        int oldCount = SiteRoster.count(activity);
        int[] oldTops = new int[oldCount];
        for (int i = 0; i < oldCount; i++) {
            oldTops[i] = screenTop(activity.siteRows.get(i).block);
        }
        int addTopBefore = screenTop(activity.addSiteBar);
        SiteRenumber.removeSite(activity, site, oldCount);
        SiteRows.rebuild(activity);
        if (SiteRoster.count(activity) == 0) {
            SiteAdder.moveToCenterFrom(activity, addTopBefore);
        } else {
            slideNeighbours(activity, site, SiteRoster.count(activity), 1, oldTops, addTopBefore);
        }
    }

    private static void restoreDuringFade(MainActivity activity, int site, SiteRow row) {
        row.block.animate().cancel();
        float shown = row.block.getAlpha();
        SiteRows.rebuild(activity);
        View block = activity.siteRows.get(site - 1).block;
        block.setAlpha(shown);
        block.animate().alpha(1f).setDuration(Motion.duration(block.getContext(), Math.round(FADE_OUT_MS * shown))).start();
        Core.syncSite(activity, site);
        activity.invalidateOptionsMenu();
    }

    private static void restoreAfterFinish(MainActivity activity, DeletedSite deleted) {
        int count = SiteRoster.count(activity);
        if (count >= SiteRoster.MAX_COUNT) {
            return;
        }
        int[] oldTops = new int[count];
        for (int i = 0; i < count; i++) {
            oldTops[i] = screenTop(activity.siteRows.get(i).block);
        }
        int addTopBefore = screenTop(activity.addSiteBar);
        SiteRenumber.insertSite(activity, deleted, count);
        SiteRows.rebuild(activity);
        View block = activity.siteRows.get(deleted.site - 1).block;
        block.setAlpha(0f);
        block.animate().alpha(1f).setDuration(Motion.duration(block.getContext(), FADE_OUT_MS)).start();
        slideNeighbours(activity, deleted.site + 1, count + 1, -1, oldTops, addTopBefore);
        Core.syncSite(activity, deleted.site);
        activity.invalidateOptionsMenu();
    }

    private static void slideNeighbours(final MainActivity activity, final int firstMoved, final int lastMoved,
                                        final int shift, final int[] oldTops, final int addTopBefore) {
        final View bar = activity.addSiteBar;
        bar.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                bar.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                long duration = Motion.duration(bar.getContext(), SLIDE_MS);
                for (int site = firstMoved; site <= lastMoved; site++) {
                    View block = activity.siteRows.get(site - 1).block;
                    block.setTranslationY(oldTops[site + shift - 1] - screenTop(block));
                    block.animate().translationY(0f).setDuration(duration).start();
                }
                bar.setTranslationY(addTopBefore - screenTop(bar));
                bar.animate().translationY(0f).setDuration(duration).start();
            }
        });
    }

    static int screenTop(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1];
    }

    private static void lock(SiteRow row) {
        for (View field : new View[]{row.title, row.url}) {
            field.setFocusable(false);
            field.setFocusableInTouchMode(false);
            field.setClickable(false);
            field.setLongClickable(false);
        }
        for (View icon : new View[]{row.favicon, row.addin}) {
            icon.setOnClickListener(null);
            icon.setClickable(false);
        }
    }
}
