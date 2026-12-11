package com.everyday.reminder;

import android.widget.Toast;
import android.app.Activity;
import android.content.DialogInterface;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

final class DialogStyle {
    private static final int MESSAGE_FILL_DEPTH = 2;
    private static final float PAGE_SIDE_INSET_DP = 24.0f;
    private static final float SHRINK_STEP_DP = 0.5f;

    static int fittedWidth(Context context) {
        android.util.DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        int inset = Px.of(PAGE_SIDE_INSET_DP, metrics.density) * 2;
        int widthByMax = Math.round(context.getResources().getDimension(R.dimen.dialog_max_width));
        return Math.min(metrics.widthPixels - inset, widthByMax);
    }

    private static final String ALERT_TITLE_ID = "alertTitle";
    private static final String ANDROID_PACKAGE = "android";
    private static final String ID_TYPE = "id";
    private static final int POSITIVE_BUTTON = -1;
    private static final int NEGATIVE_BUTTON = -2;

    private DialogStyle() {
    }

    static void applyDark(Context context, AlertDialog dialog) {
        boolean dark = ThemeController.isDark(context);
        float radius = CornerChoice.radiusPx(context);
        GradientDrawable background = new GradientDrawable();
        background.setColor(dark ? Palette.DARK_DIALOG_BG : Palette.LIGHT_DIALOG_BG);
        background.setCornerRadius(radius);
        dialog.getWindow().setBackgroundDrawable(background);
        if (!dark) {
            return;
        }
        TextView title = titleView(context, dialog);
        if (title != null) {
            title.setTextColor(Palette.DARK_TEXT);
        }
        TextView message = (TextView) dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(Palette.DARK_TEXT);
        }
        dialog.getButton(POSITIVE_BUTTON).setTextColor(Palette.DARK_TEXT);
        dialog.getButton(NEGATIVE_BUTTON).setTextColor(Palette.DARK_TEXT);
    }

    static void alignToPage(Context context, AlertDialog dialog) {
        dialog.getWindow().setLayout(fittedWidth(context), ViewGroup.LayoutParams.WRAP_CONTENT);
        final float density = context.getResources().getDisplayMetrics().density;
        int side = Math.round(PAGE_SIDE_INSET_DP * density);
        final TextView message = (TextView) dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setPadding(side, message.getPaddingTop(), side, message.getPaddingBottom());
            message.setSingleLine(false);
            message.setMaxLines(Integer.MAX_VALUE);
            message.setEllipsize(null);
            message.setHorizontallyScrolling(false);
            fillWidth(message, MESSAGE_FILL_DEPTH);
        }
        final TextView title = titleView(context, dialog);
        if (title != null) {
            title.setPadding(side, title.getPaddingTop(), side, title.getPaddingBottom());
            title.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
            title.setEllipsize(null);
            title.post(new Runnable() {
                @Override
                public void run() {
                    if (message != null) {
                        alignStart(title, message);
                    }
                }
            });
        }
    }

    /** Makes the view and its nearest ancestors fill the dialog width, so the text can wrap inside it. */
    private static void fillWidth(View view, int depth) {
        View current = view;
        for (int level = 0; level <= depth && current != null; level++) {
            ViewGroup.LayoutParams params = current.getLayoutParams();
            if (params != null) {
                params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                current.setLayoutParams(params);
            }
            android.view.ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        view.requestLayout();
    }

    private static void alignStart(TextView title, TextView message) {
        title.setTranslationX(0f);
        int[] titleAt = new int[2];
        int[] messageAt = new int[2];
        title.getLocationInWindow(titleAt);
        message.getLocationInWindow(messageAt);
        title.setTranslationX(messageAt[0] - titleAt[0]);
    }


    static void firstHint(Context context, String key, boolean withButtons) {
        android.content.SharedPreferences prefs = Prefs.of(context);
        String prefKey = "hint_" + key;
        if (!prefs.getBoolean(prefKey, false)) {
            prefs.edit().putBoolean(prefKey, true).apply();
            Feedback.toast(context, EverydayApp.s(withButtons ? R.string.str_74 : R.string.str_73), Toast.LENGTH_SHORT);
        }
    }

    static Dialog newPageDialog(Activity activity, View content) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return dialog;
    }

    static GradientDrawable roundedSurface(Context context, int color) {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(color);
        surface.setCornerRadius(CornerChoice.radiusPx(context));
        return surface;
    }

    static void moveToBackOnCancel(final Activity activity, Dialog dialog) {
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface cancelled) {
                activity.moveTaskToBack(true);
            }
        });
    }

    static void dismissOnOutsideTouch(final Dialog dialog) {
        dismissOnOutsideTouch(dialog, new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();
            }
        });
    }

    static void dismissOnOutsideTouch(final Dialog dialog, final Runnable onOutside) {
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        final View decor = window.getDecorView();
        decor.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getActionMasked() != MotionEvent.ACTION_DOWN) {
                    return false;
                }
                View content = decor.findViewById(android.R.id.content);
                if (!(content instanceof ViewGroup) || ((ViewGroup) content).getChildCount() == 0) {
                    return false;
                }
                View panel = content;
                int[] location = new int[2];
                panel.getLocationOnScreen(location);
                float rawX = event.getRawX();
                float rawY = event.getRawY();
                boolean inside = rawX >= location[0] && rawX <= location[0] + panel.getWidth()
                        && rawY >= location[1] && rawY <= location[1] + panel.getHeight();
                if (inside) {
                    return false;
                }
                onOutside.run();
                return true;
            }
        });
    }

    private static TextView titleView(Context context, AlertDialog dialog) {
        int id = context.getResources().getIdentifier(ALERT_TITLE_ID, ID_TYPE, ANDROID_PACKAGE);
        return (TextView) dialog.findViewById(id);
    }
}
