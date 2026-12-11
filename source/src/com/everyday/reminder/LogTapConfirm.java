package com.everyday.reminder;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.view.View;
import android.widget.ImageView;
import java.util.List;

/** Delete and copy in the log dialog: a first tap arms the icon, a second tap inside the window runs the action. */
final class LogTapConfirm {
    private static final long INITIAL_TIMESTAMP = 0L;
    private static final long COPY_CONFIRM_MS = 1000L;
    private static final int TOAST_DURATION = 0;

    private final Activity activity;
    private final ImageView deleteIcon;
    private final ImageView copyIcon;
    private final List<String> lines;
    private final int textColor;
    private final int copiedColor;
    private final Runnable reload;
    private final long[] deleteTapAt = {INITIAL_TIMESTAMP};
    private final long[] copyTapAt = {INITIAL_TIMESTAMP};
    private final Runnable resetDeleteIcon = new Runnable() {
        @Override
        public void run() {
            deleteIcon.setColorFilter(lines.isEmpty() ? Palette.GREY : textColor, PorterDuff.Mode.SRC_IN);
        }
    };
    private final Runnable resetCopyIcon = new Runnable() {
        @Override
        public void run() {
            copyIcon.setImageResource(R.drawable.ic_copy);
            copyIcon.setColorFilter(lines.isEmpty() ? Palette.GREY : textColor, PorterDuff.Mode.SRC_IN);
        }
    };

    LogTapConfirm(Activity activity, ImageView deleteIcon, ImageView copyIcon, List<String> lines,
                  int textColor, int copiedColor, Runnable reload) {
        this.activity = activity;
        this.deleteIcon = deleteIcon;
        this.copyIcon = copyIcon;
        this.lines = lines;
        this.textColor = textColor;
        this.copiedColor = copiedColor;
        this.reload = reload;
    }

    void bind() {
        deleteIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onDeleteTap();
            }
        });
        copyIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onCopyTap();
            }
        });
    }

    private void onDeleteTap() {
        Haptics.pulse(activity);
        long now = System.currentTimeMillis();
        if (now - deleteTapAt[0] < Constants.FALLBACK_SHOW_MS) {
            deleteTapAt[0] = 0;
            LogStore.clearAsync(activity, new Runnable() {
                @Override
                public void run() {
                    Feedback.cancelToasts();
                    reload.run();
                }
            });
            return;
        }
        deleteTapAt[0] = now;
        copyTapAt[0] = 0;
        copyIcon.removeCallbacks(resetCopyIcon);
        resetCopyIcon.run();
        deleteIcon.setColorFilter(Palette.ALERT, PorterDuff.Mode.SRC_IN);
        deleteIcon.removeCallbacks(resetDeleteIcon);
        deleteIcon.postDelayed(resetDeleteIcon, Constants.FALLBACK_SHOW_MS);
        Feedback.toast(activity, EverydayApp.s(R.string.str_47), TOAST_DURATION);
    }

    private void onCopyTap() {
        Haptics.pulse(activity);
        long now = System.currentTimeMillis();
        if (now - copyTapAt[0] < Constants.FALLBACK_SHOW_MS) {
            copyTapAt[0] = 0;
            Feedback.copyText(activity, EverydayApp.s(R.string.str_45), LogDays.buildCopyText(lines),
                    EverydayApp.s(R.string.str_48));
            copyIcon.setImageResource(R.drawable.ic_check);
            copyIcon.setColorFilter(Palette.POSITIVE_DARK, PorterDuff.Mode.SRC_IN);
            copyIcon.removeCallbacks(resetCopyIcon);
            copyIcon.postDelayed(resetCopyIcon, COPY_CONFIRM_MS);
            return;
        }
        copyTapAt[0] = now;
        deleteTapAt[0] = 0;
        deleteIcon.removeCallbacks(resetDeleteIcon);
        resetDeleteIcon.run();
        copyIcon.setColorFilter(copiedColor, PorterDuff.Mode.SRC_IN);
        copyIcon.removeCallbacks(resetCopyIcon);
        copyIcon.postDelayed(resetCopyIcon, Constants.FALLBACK_SHOW_MS);
        Feedback.toast(activity, EverydayApp.s(R.string.str_49), TOAST_DURATION);
    }
}
