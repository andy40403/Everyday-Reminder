package com.everyday.reminder;


import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.PopupMenu;

final class MoreFeaturesControls {
    private MoreFeaturesControls() {
    }

    static String themeLabel(MainActivity activity) {
        return EverydayApp.s(R.string.str_theme_label) + "：" + EverydayApp.s(ThemeController.currentChoice(activity).labelRes());
    }

    static void showThemeMenu(final MainActivity activity, final Button anchor) {
        Context themed = new ContextThemeWrapper(activity, ThemeController.isDark(activity)
                ? android.R.style.Theme_Material : android.R.style.Theme_Material_Light);
        PopupMenu popup = new PopupMenu(themed, anchor);
        for (ThemeChoice choice : ThemeChoice.values()) {
            popup.getMenu().add(Menu.NONE, choice.ordinal(), choice.ordinal(), EverydayApp.s(choice.labelRes()));
        }
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                ThemeController.choose(activity, ThemeChoice.values()[item.getItemId()]);
                anchor.setText(themeLabel(activity));
                MoreFeaturesDialog.refit(activity);
                return true;
            }
        });
        popup.show();
    }

    static String cornerLabel(MainActivity activity) {
        return EverydayApp.s(R.string.str_corner_label) + "：" + EverydayApp.s(CornerChoice.current(activity).labelRes);
    }

    private static String cornerOptionText(CornerChoice choice) {
        return EverydayApp.s(choice.labelRes) + " " + Math.round(choice.dp) + "dp";
    }

    static void showCornerMenu(final MainActivity activity, final Button anchor) {
        final PopupMenu popup = new PopupMenu(themedContext(activity), anchor);
        CornerChoice[] choices = CornerChoice.values();
        for (int index = 0; index < choices.length; index++) {
            popup.getMenu().add(Menu.NONE, index, index, cornerOptionText(choices[index]));
        }
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                CornerChoice.choose(activity, CornerChoice.values()[item.getItemId()]);
                anchor.setText(cornerLabel(activity));
                applyCorners(activity);
                return true;
            }
        });
        popup.show();
    }

    static void applyCorners(MainActivity activity) {
        BottomBar.repaintAddRow(activity);
        ThemePainter.repaintIconCorners(activity);
        if (activity.openMoreFeatures != null) {
            MoreFeaturesTheme.repaint(activity, activity.openMoreFeatures);
        }
    }

    static String languageLabel(MainActivity activity) {
        return EverydayApp.s(R.string.str_lang_label) + "：" + EverydayApp.s(AppLanguage.saved(activity).labelRes());
    }

    static void showLanguageMenu(MainActivity activity, final Button anchor) {
        final PopupMenu popup = new PopupMenu(themedContext(activity), anchor);
        AppLanguage[] languages = AppLanguage.values();
        for (int index = 0; index < languages.length; index++) {
            popup.getMenu().add(Menu.NONE, index, index, EverydayApp.s(languages[index].labelRes()));
        }
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                selectLanguage(activity, anchor, AppLanguage.values()[item.getItemId()]);
                return true;
            }
        });
        popup.show();
    }

    private static void selectLanguage(MainActivity activity, Button anchor, AppLanguage language) {
        Core.prefs(activity).edit().putString(Prefs.LANGUAGE, language.localeTag()).apply();
        activity.refreshLanguage();
    }

    static String browserLabel(MainActivity activity) {
        String saved = Core.prefs(activity).getString(Prefs.BROWSER, "");
        String name = EverydayApp.s(R.string.str_browser_none);
        if (!saved.isEmpty() && !BrowserResolver.SYSTEM_CHOICE.equals(saved)) {
            name = savedBrowserName(activity, saved);
        }
        return EverydayApp.s(R.string.str_browser_label) + "：" + name;
    }

    private static String savedBrowserName(MainActivity activity, String saved) {
        String[] packages = activity.browsers.packages();
        if (packages.length == 0) {
            return Core.prefs(activity).getString(Prefs.BROWSER_LABEL, EverydayApp.s(R.string.str_browser_none));
        }
        for (int index = 0; index < packages.length; index++) {
            if (packages[index].equals(saved)) {
                return activity.browsers.labelAt(index);
            }
        }
        return EverydayApp.s(R.string.str_browser_none);
    }

    static void showBrowserMenu(MainActivity activity, Button anchor) {
        BrowserPicker.show(activity, anchor);
    }

    private static Context themedContext(MainActivity activity) {
        return new ContextThemeWrapper(activity, ThemeController.isDark(activity)
                ? android.R.style.Theme_Material : android.R.style.Theme_Material_Light);
    }
}
