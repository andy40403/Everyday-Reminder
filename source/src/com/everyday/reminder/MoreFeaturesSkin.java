package com.everyday.reminder;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

final class MoreFeaturesSkin {
    static final String VERSION_TAG = "more-features-version";

    private final GradientDrawable surface;
    private final float strokePx;
    private final List<TextView> texts = new ArrayList<>();
    private final List<Button> buttons = new ArrayList<>();
    private View version;

    private MoreFeaturesSkin(GradientDrawable surface, float strokePx) {
        this.surface = surface;
        this.strokePx = strokePx;
    }

    static MoreFeaturesSkin collect(View root, GradientDrawable surface, float strokePx) {
        MoreFeaturesSkin skin = new MoreFeaturesSkin(surface, strokePx);
        skin.walk(root);
        return skin;
    }

    void recolor(int bg, int ink, int versionColor) {
        surface.setColor(bg);
        for (int index = 0; index < texts.size(); index++) {
            texts.get(index).setTextColor(ink);
        }
        for (int index = 0; index < buttons.size(); index++) {
            paintButton(buttons.get(index), ink);
        }
        if (version instanceof TextView) {
            ((TextView) version).setTextColor(versionColor);
        }
    }

    private void walk(View view) {
        if (VERSION_TAG.equals(view.getTag())) {
            version = view;
            if (view instanceof Button) {
                buttons.add((Button) view);
            }
        } else if (view instanceof Button && view.getBackground() instanceof GradientDrawable) {
            buttons.add((Button) view);
        } else if (view instanceof TextView) {
            texts.add((TextView) view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                walk(group.getChildAt(index));
            }
        }
    }

    private void paintButton(Button button, int ink) {
        button.setTextColor(ink);
        Drawable background = button.getBackground();
        if (background instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) background;
            ((GradientDrawable) layers.getDrawable(0)).setStroke(Math.round(strokePx), ink);
            layers.getDrawable(1).setTint(ink);
            return;
        }
        GradientDrawable border = (GradientDrawable) background;
        border.setStroke(Math.round(strokePx), ink);
        Drawable icon = button.getCompoundDrawables()[0];
        if (icon != null) {
            icon.setTint(ink);
        }
    }
}
