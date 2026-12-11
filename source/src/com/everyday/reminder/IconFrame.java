package com.everyday.reminder;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;

final class IconFrame {
    private IconFrame() {
    }

    static void raiseBorder(ImageView view) {
        CornerChoice.clipToRadius(view);
        Drawable border = view.getBackground();
        if (border == null || view.getForeground() != null) {
            return;
        }
        if (border instanceof GradientDrawable) {
            ((GradientDrawable) border).setCornerRadius(CornerChoice.radiusPx(view.getContext()));
        }
        view.setBackground(null);
        view.setForeground(border);
    }
}
