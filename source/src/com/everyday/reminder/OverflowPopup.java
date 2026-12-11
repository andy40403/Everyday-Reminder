package com.everyday.reminder;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import java.lang.reflect.Method;

/** Shows the options items in a popup whose theme follows the app's current theme. */
final class OverflowPopup {
    static final int TRIGGER_ITEM_ID = 1000;
    private static final int ANCHOR_SIZE_PX = 1;
    private static final String GROUP_DIVIDER_METHOD = "setGroupDividerEnabled";

    private OverflowPopup() {
    }

    static void showFromTrigger(final MainActivity activity) {
        final FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        final View anchor = new View(activity);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ANCHOR_SIZE_PX, ANCHOR_SIZE_PX, Gravity.TOP | Gravity.END);
        decor.addView(anchor, params);
        show(activity, anchor, new Runnable() {
            @Override
            public void run() {
                decor.removeView(anchor);
            }
        });
    }

    static void tintTrigger(MainActivity activity, MenuItem trigger) {
        if (trigger == null) {
            return;
        }
        android.graphics.drawable.Drawable icon = activity.getDrawable(R.drawable.ic_more_v).mutate();
        icon.setTint(ThemeController.isDark(activity) ? Palette.DARK_TEXT : Palette.LIGHT_TEXT);
        trigger.setIcon(icon);
    }

    private static void show(final MainActivity activity, View anchor, final Runnable onDismiss) {
        final PopupMenu popup = new PopupMenu(themedContext(activity), anchor, Gravity.END);
        final OpenMenu.Closer closer = new OpenMenu.Closer() {
            @Override
            public void close() {
                popup.dismiss();
            }
        };
        popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());
        enableGroupDividers(popup.getMenu());
        MenuCheckStates.checkCreateItems(activity, popup.getMenu());
        OptionsMenuSetup.prepare(activity, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                return MenuToggles.handle(activity, item) || MenuCommands.handle(activity, item);
            }
        });
        popup.setOnDismissListener(new PopupMenu.OnDismissListener() {
            @Override
            public void onDismiss(PopupMenu menu) {
                OpenMenu.release(closer);
                onDismiss.run();
            }
        });
        OpenMenu.claim(closer);
        popup.show();
    }

    private static void enableGroupDividers(Menu menu) {
        try {
            Method method = menu.getClass().getMethod(GROUP_DIVIDER_METHOD, boolean.class);
            method.invoke(menu, true);
        } catch (ReflectiveOperationException unavailable) {
            return;
        }
    }

    private static Context themedContext(MainActivity activity) {
        return new ContextThemeWrapper(activity, ThemeController.isDark(activity)
                ? android.R.style.Theme_Material : android.R.style.Theme_Material_Light);
    }
}
