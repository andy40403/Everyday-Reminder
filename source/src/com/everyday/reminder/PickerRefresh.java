package com.everyday.reminder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import java.util.List;

final class PickerRefresh {
    private static final float PULL_DISTANCE_DP = 216.0f;
    private static final float PULL_RESISTANCE = 0.5f;
    private static final long PULL_SETTLE_MS = 200L;
    private static final long PULL_BACK_MS = 150L;
    private static final long SPIN_LOOP_MS = 900L;
    private static final float FULL_TURN_DEGREES = 360.0f;
    private static final float SPIN_TURN_MS = 900.0f;
    private static final long MIN_SETTLE_MS = 80L;
    private static final long TINT_MS = 250L;

    private PickerRefresh() {
    }

    static void finishSpin(ObjectAnimator spinAnimator, final ImageView refreshButton) {
        spinAnimator.cancel();
        float rotation = refreshButton.getRotation();
        float target = ((float) Math.ceil(rotation / FULL_TURN_DEGREES)) * FULL_TURN_DEGREES;
        if (target > rotation) {
            long duration = Math.max(MIN_SETTLE_MS, Math.round((SPIN_TURN_MS * (target - rotation)) / FULL_TURN_DEGREES));
            ObjectAnimator settle = ObjectAnimator.ofFloat((View) refreshButton, View.ROTATION, rotation, target);
            settle.setDuration(Motion.duration(refreshButton.getContext(), duration));
            settle.setInterpolator(new LinearInterpolator());
            settle.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animator) {
                    refreshButton.setRotation(0.0f);
                }
            });
            settle.start();
            return;
        }
        refreshButton.setRotation(0.0f);
    }

    static void bindRefreshButton(ImageView refreshButton, final Runnable refresh) {
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                refresh.run();
            }
        });
    }

    static void attachPullGesture(final ListView listView, final Runnable refresh, float density) {
        final float pullDistancePx = PULL_DISTANCE_DP * density;
        final float[] touchStartY = {-1.0f};
        listView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    touchStartY[0] = event.getY();
                } else if (action == MotionEvent.ACTION_MOVE) {
                    onDrag(listView, event.getY(), touchStartY, pullDistancePx, refresh);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (touchStartY[0] >= 0.0f) {
                        listView.animate().translationY(0.0f).setDuration(Motion.duration(listView.getContext(), PULL_SETTLE_MS)).start();
                    }
                    touchStartY[0] = -1.0f;
                }
                return false;
            }
        });
    }

    private static void onDrag(ListView listView, float currentY, float[] touchStartY, float pullDistancePx, Runnable refresh) {
        if (touchStartY[0] < 0.0f || !AppPicker.atTop(listView)) {
            return;
        }
        float dragY = currentY - touchStartY[0];
        if (dragY <= 0.0f) {
            if (listView.getTranslationY() != 0.0f) {
                listView.animate().translationY(0.0f).setDuration(Motion.duration(listView.getContext(), PULL_BACK_MS)).start();
            }
            return;
        }
        listView.animate().cancel();
        listView.setTranslationY(Math.min(dragY, pullDistancePx) * PULL_RESISTANCE);
        if (dragY >= pullDistancePx) {
            touchStartY[0] = -1.0f;
            refresh.run();
            listView.animate().translationY(0.0f).setDuration(Motion.duration(listView.getContext(), PULL_SETTLE_MS)).start();
        }
    }

    interface Applier {
        void apply(List<AppPicker.Entry> entries);
    }

    static void loadInitial(final Activity activity, final Dialog dialog, final ListView listView,
                            final ProgressBar loadingBar, final ProgressBar refreshBar, final ImageView refreshButton,
                            final int textColor, final Applier applier) {
        beginLoading(listView, loadingBar);
        runLoad(activity, dialog, listView, loadingBar, refreshBar, refreshButton, textColor, applier,
                new NoSpin(), new Preparation() {
                    @Override
                    public void run() {
                    }
                });
    }

    static void refreshAll(final Activity activity, final Dialog dialog, final ListView listView,
                           final ProgressBar loadingBar, final ProgressBar refreshBar, final ImageView refreshButton,
                           final int textColor, final Applier applier) {
        beginLoading(listView, loadingBar);
        if (refreshButton.getTag() != null) {
            return;
        }
        refreshButton.setTag(Boolean.TRUE);
        refreshButton.setEnabled(false);
        tintIcon(refreshButton, textColor, Palette.GREY);
        SpinState spin = startSpin(refreshButton);
        refreshBar.setIndeterminate(false);
        refreshBar.setProgress(0);
        refreshBar.setVisibility(View.VISIBLE);
        final Handler handler = new Handler(Looper.getMainLooper());
        final java.util.concurrent.atomic.AtomicInteger latestPercent = new java.util.concurrent.atomic.AtomicInteger(0);
        final java.util.concurrent.atomic.AtomicBoolean updatePending = new java.util.concurrent.atomic.AtomicBoolean(false);
        final Runnable applyProgress = new Runnable() {
            @Override
            public void run() {
                updatePending.set(false);
                if (dialog.isShowing()) {
                    refreshBar.setProgress(latestPercent.get());
                }
            }
        };
        runLoad(activity, dialog, listView, loadingBar, refreshBar, refreshButton, textColor, applier, spin,
                new Preparation() {
                    @Override
                    public void run() {
                        AppCache.rebuild(activity, new AppCache.Progress() {
                            @Override
                            public void onStep(final int done, final int total) {
                                int percent = total > 0 ? (done * 100) / total : 100;
                                int previous = latestPercent.getAndSet(percent);
                                if (previous != percent && updatePending.compareAndSet(false, true)) {
                                    handler.post(applyProgress);
                                }
                            }
                        });
                        AppPicker.CACHE = null;
                        AppPicker.ICONS.evictAll();
                    }
                });
    }

    private static void beginLoading(ListView listView, ProgressBar loadingBar) {
        listView.setVisibility(View.GONE);
        loadingBar.setVisibility(View.VISIBLE);
    }

    private static SpinState startSpin(ImageView refreshButton) {
        ObjectAnimator spinAnimator = ObjectAnimator.ofFloat((View) refreshButton, View.ROTATION, 0.0f, FULL_TURN_DEGREES);
        spinAnimator.setDuration(Motion.duration(refreshButton.getContext(), SPIN_LOOP_MS));
        spinAnimator.setRepeatCount(ValueAnimator.INFINITE);
        spinAnimator.setInterpolator(new LinearInterpolator());
        if (Motion.scale(refreshButton.getContext()) > 0f) {
            spinAnimator.start();
        }
        return new RunningSpin(spinAnimator);
    }

    private static void runLoad(final Activity activity, final Dialog dialog, final ListView listView,
                                final ProgressBar loadingBar, final ProgressBar refreshBar,
                                final ImageView refreshButton, final int textColor, final Applier applier,
                                final SpinState spin, final Preparation preparation) {
        final PackageManager packageManager = activity.getPackageManager();
        final Handler handler = new Handler(Looper.getMainLooper());
        Workers.dedicated(new Runnable() {
            @Override
            public void run() {
                preparation.run();
                final List<AppPicker.Entry> entries = AppPicker.loadItems(activity, packageManager);
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        spin.stop(refreshButton);
                        refreshButton.setEnabled(true);
                        tintIcon(refreshButton, Palette.GREY, textColor);
                        refreshButton.setTag(null);
                        if (dialog.isShowing()) {
                            applier.apply(entries);
                            loadingBar.setVisibility(View.GONE);
                            refreshBar.setVisibility(View.GONE);
                            listView.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        }, "picker-refresh");
    }

    interface Preparation {
        void run();
    }

    interface SpinState {
        void stop(ImageView refreshButton);
    }

    private static final class NoSpin implements SpinState {
        @Override
        public void stop(ImageView refreshButton) {
        }
    }

    private static final class RunningSpin implements SpinState {
        private final ObjectAnimator animator;

        RunningSpin(ObjectAnimator animator) {
            this.animator = animator;
        }

        @Override
        public void stop(ImageView refreshButton) {
            finishSpin(this.animator, refreshButton);
        }
    }

    static void tintIcon(final ImageView icon, int fromColor, int toColor) {
        ValueAnimator tint = ValueAnimator.ofArgb(fromColor, toColor);
        tint.setDuration(Motion.duration(icon.getContext(), TINT_MS));
        tint.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animator) {
                icon.setColorFilter(((Integer) animator.getAnimatedValue()).intValue(), PorterDuff.Mode.SRC_IN);
            }
        });
        tint.start();
    }
}
