package com.everyday.reminder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

final class SiteRows {
    private static final float SITE_GAP_DP = 48.0f;

    private SiteRows() {
    }

    static void build(MainActivity activity) {
        ViewGroup root = (ViewGroup) activity.root;
        LayoutInflater inflater = LayoutInflater.from(AppLanguage.wrap(activity));
        float density = activity.getResources().getDisplayMetrics().density;
        int count = SiteRoster.count(activity);
        for (int site = 1; site <= count; site++) {
            if (site > 1) {
                root.addView(gap(activity, density));
            }
            View block = inflater.inflate(R.layout.site_block, root, false);
            root.addView(block);
            activity.siteRows.add(new SiteRow(block));
        }
    }

    static android.text.method.KeyListener templateKeyListener(Context context) {
        View block = LayoutInflater.from(AppLanguage.wrap(context)).inflate(R.layout.site_block, null, false);
        return new SiteRow(block).url.getKeyListener();
    }

    static void rebuild(MainActivity activity) {
        View focused = activity.getCurrentFocus();
        if (focused != null) {
            focused.clearFocus();
        }
        activity.suppressSave = true;
        ViewGroup rootGroup = (ViewGroup) activity.root;
        rootGroup.removeAllViews();
        activity.siteRows.clear();
        build(activity);
        rootGroup.addView(activity.addSiteBar, activity.addSiteBar.getLayoutParams());
        activity.siteRows.clearShownKeys();
        bindAll(activity);
        activity.suppressSave = false;
        InputFocus.applyImeActions(SiteViews.allEdits(activity));
        ThemeController.applyStored(activity);
        SiteIcons.refreshIconsIfChanged(activity);
        BottomBar.repaintAddRow(activity);
    }

    static void bindAll(MainActivity activity) {
        for (int site = 1; site <= activity.siteRows.size(); site++) {
            SiteFields.bindRow(activity, site);
        }
    }

    static View addRow(MainActivity activity) {
        ViewGroup root = (ViewGroup) activity.root;
        float density = activity.getResources().getDisplayMetrics().density;
        int addIndex = root.indexOfChild(activity.addSiteBar);
        if (!activity.siteRows.isEmpty()) {
            root.addView(gap(activity, density), addIndex);
            addIndex++;
        }
        View block = LayoutInflater.from(AppLanguage.wrap(activity)).inflate(R.layout.site_block, root, false);
        root.addView(block, addIndex);
        activity.siteRows.add(new SiteRow(block));
        ThemeController.applyStored(activity);
        return block;
    }

    private static View gap(Context context, float density) {
        View gap = new View(context);
        gap.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Px.of(SITE_GAP_DP, density)));
        return gap;
    }
}
