package com.everyday.reminder;

import android.app.Activity;
import android.app.Dialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.LruCache;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.everyday.reminder.AppCache;
import java.lang.ref.SoftReference;
import java.util.List;

/* loaded from: classes.dex */
final class AppPicker {
    static SoftReference<List<Entry>> CACHE;
    static final LruCache<String, Drawable> ICONS = new LruCache<>(256);

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public interface Listener {
        void onApp(int site, String packageName, String label, Dialog picker);

        void onNone(int site, Dialog picker);

        void onUrl(int site, Dialog picker);

        boolean addingNewSite();

        void onDelete(int site, Dialog picker);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Entry {
        final String label;
        final String pkg;

        Entry(String str, String str2) {
            this.pkg = str;
            this.label = str2;
        }
    }

    private static int iconPx(Context context) {
        return Math.round(36.0f * context.getResources().getDisplayMetrics().density);
    }

    static Drawable scaledIcon(Context context, Drawable drawable) {
        int iconPx = iconPx(context);
        Bitmap createBitmap = Bitmap.createBitmap(iconPx, iconPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        drawable.setBounds(0, 0, iconPx, iconPx);
        drawable.draw(canvas);
        return new BitmapDrawable(context.getResources(), createBitmap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Drawable iconFor(Context context, PackageManager packageManager, String str) {
        Drawable loadIcon;
        Drawable drawable = ICONS.get(str);
        if (drawable == null && (loadIcon = AppCache.loadIcon(context, packageManager, str)) != null) {
            Drawable scaledIcon = scaledIcon(context, loadIcon);
            ICONS.put(str, scaledIcon);
            return scaledIcon;
        }
        return drawable;
    }

    private AppPicker() {
    }

    public static void show(final Activity activity, final int site, final boolean wasApp, final Listener listener) {
        final PickerTheme theme = PickerTheme.load(activity);
        final PickerViews views = PickerLayout.build(activity, theme);
        attachSearch(activity, views, theme, site, wasApp, listener);
        Runnable refresh = new Runnable() {
            @Override
            public void run() {
                refreshAll(activity, views, theme, site, wasApp, listener);
            }
        };
        PickerRefresh.bindRefreshButton(views.refreshIcon, refresh);
        if (listener.addingNewSite()) {
            views.trashIcon.setVisibility(android.view.View.GONE);
        }
        TooltipHint.attach(views.refreshIcon, EverydayApp.s(R.string.str_tip_refresh));
        TooltipHint.attach(views.trashIcon, EverydayApp.s(R.string.str_tip_trash_site));
        final long[] trashTapAt = {0};
        final Runnable resetTrash = new Runnable() {
            @Override
            public void run() {
                views.trashIcon.setColorFilter(theme.iconInk, android.graphics.PorterDuff.Mode.SRC_IN);
            }
        };
        views.trashIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long now = System.currentTimeMillis();
                if (now - trashTapAt[0] < Constants.FALLBACK_SHOW_MS) {
                    trashTapAt[0] = 0;
                    listener.onDelete(site, views.dialog);
                    return;
                }
                trashTapAt[0] = now;
                views.trashIcon.removeCallbacks(resetTrash);
                views.trashIcon.setColorFilter(Palette.ALERT, android.graphics.PorterDuff.Mode.SRC_IN);
                views.trashIcon.postDelayed(resetTrash, Constants.FALLBACK_SHOW_MS);
                Feedback.toast(activity, EverydayApp.s(R.string.str_del_site_confirm), android.widget.Toast.LENGTH_SHORT);
            }
        });
        PickerRefresh.attachPullGesture(views.listView, refresh, theme.density);
        PickerLayout.applyWindow(activity, views.dialog);
        views.dialog.show();
        DialogStyle.dismissOnOutsideTouch(views.dialog);
        DialogStyle.firstHint(activity, "picker", false);
        loadInitial(activity, views, theme, site, wasApp, listener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean atTop(ListView listView) {
        return listView.getChildCount() > 0 && listView.getFirstVisiblePosition() == 0 && listView.getChildAt(0).getTop() >= listView.getListPaddingTop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    static void loadInitial(final Activity activity, final PickerViews views, final PickerTheme theme,
                            final int site, final boolean wasApp, final Listener listener) {
        PickerRefresh.loadInitial(activity, views.dialog, views.listView, views.centerSpinner, views.loadingBar,
                views.refreshIcon, theme.ink, applierFor(activity, views, theme, site, wasApp, listener));
    }

    static void refreshAll(final Activity activity, final PickerViews views, final PickerTheme theme,
                           final int site, final boolean wasApp, final Listener listener) {
        PickerRefresh.refreshAll(activity, views.dialog, views.listView, views.centerSpinner, views.loadingBar,
                views.refreshIcon, theme.ink, applierFor(activity, views, theme, site, wasApp, listener));
    }

    private static PickerRefresh.Applier applierFor(final Activity activity, final PickerViews views,
                                                    final PickerTheme theme, final int site, final boolean wasApp,
                                                    final Listener listener) {
        return new PickerRefresh.Applier() {
            @Override
            public void apply(List<Entry> entries) {
                views.search.replaceAll(entries);
                showEntries(activity, views, theme, views.search.visible(), site, wasApp, listener);
            }
        };
    }

    private static void attachSearch(final Activity activity, final PickerViews views, final PickerTheme theme,
                                     final int site, final boolean wasApp, final Listener listener) {
        views.searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                views.search.changeQuery(editable.toString());
                showEntries(activity, views, theme, views.search.visible(), site, wasApp, listener);
            }
        });
    }

    private static void showEntries(Activity activity, PickerViews views, PickerTheme theme, final List<Entry> entries, final int site, final boolean wasApp, final Listener listener) {
        final Dialog dialog = views.dialog;
        final String current = wasApp ? Core.prefs(activity).getString(SiteStore.urlKey(site), "") : null;
        views.listView.setAdapter((ListAdapter) PickerAdapter.create(activity, entries, theme.ink, theme.pad, theme.density, wasApp,
                !wasApp && !listener.addingNewSite(), current));
        views.listView.setFastScrollEnabled(true);
        views.listView.setFastScrollAlwaysVisible(true);
        final int headerCount = wasApp ? 3 : 2;
        views.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 2) {
                    if (wasApp) {
                        listener.onNone(site, dialog);
                    } else {
                        listener.onUrl(site, dialog);
                    }
                    return;
                }
                if (wasApp && position == 2) {
                    dialog.dismiss();
                    return;
                }
                Entry entry = entries.get(position - headerCount - 1);
                if (entry.pkg != null) {
                    if (!wasApp || !entry.pkg.equals(current)) {
                        listener.onApp(site, entry.pkg, entry.label, dialog);
                    } else {
                        dialog.dismiss();
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<Entry> loadItems(Context context, PackageManager packageManager) {
        return AppListLoader.load(context, packageManager);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    public static TextView text(Context context, String str, float f, int i, boolean z) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        if (z) {
            textView.setTypeface(null, 1);
        }
        return textView;
    }
}
