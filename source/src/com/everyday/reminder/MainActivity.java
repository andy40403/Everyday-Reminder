package com.everyday.reminder;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.text.style.AbsoluteSizeSpan;
import android.text.Spanned;
import android.text.SpannableString;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.method.KeyListener;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    private static final long BROWSER_TTL_MS = 0;
    private static final int LIGHT_TEXT = Palette.LIGHT_TEXT;
    android.widget.LinearLayout addSiteBar;
    FrameLayout completionButton;
    final BrowserRegistry browsers = new BrowserRegistry();
    View frameView;
    Menu optionsMenu;
    KeyListener origKey;
    View root;
    View scrollView;
    boolean suppressSave;
    final SiteTally siteTally = new SiteTally(this);
    int versionTaps;
    long eggShownAt;
    Object eggToken = new Object();
    final SystemBars systemBars = new SystemBars();
    String titleText = "Everyday";
    int overflowColor = LIGHT_TEXT;
    final SiteList siteRows = new SiteList();
    final SiteUndo siteUndo = new SiteUndo(this);
    final NotifFlow notifFlow = new NotifFlow(this);
    android.app.Dialog openMoreFeatures;
    boolean aboutOpen;
    boolean optionsMenuOpen;
    int limitTapCount;
    long addLockedUntil;

    private static void applySystemBarInsets(View frame) {
        frame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        frame.requestApplyInsets();
    }

    void refreshLanguage() {
        this.titleText = EverydayApp.s(R.string.app_name);
        applyActionBarStyle();
        invalidateOptionsMenu();
        SiteRows.rebuild(this);
        BottomBar.repaintAddRow(this);
        siteUndo.refreshText();
        MoreFeaturesDialog.refreshLanguage(this);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppLanguage.wrap(base));
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        OptionsMenuSetup.create(this, menu);
        return true;
    }

    public boolean onPrepareOptionsMenu(Menu menu) {
        OverflowPopup.tintTrigger(this, menu.findItem(OverflowPopup.TRIGGER_ITEM_ID));
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    protected void onPause() {
        if (this.optionsMenuOpen) {
            closeOptionsMenu();
        }
        super.onPause();
    }

    @Override
    protected void onStop() {
        this.limitTapCount = 0;
        this.versionTaps = 0;
        this.eggShownAt = 0L;
        super.onStop();
    }

    @Override
    public boolean onMenuOpened(int featureId, Menu menu) {
        this.optionsMenuOpen = true;
        return super.onMenuOpened(featureId, menu);
    }

    @Override
    public void onPanelClosed(int featureId, Menu menu) {
        this.optionsMenuOpen = false;
        super.onPanelClosed(featureId, menu);
    }

    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        applySystemBarInsets(findViewById(R.id.frame));
        ThemeController.paintLaunchBackground(this, findViewById(R.id.scroll));
        notifFlow.setFirstLaunch(LaunchTracker.recordLaunch(this));
        KeyboardWatcher.attach(this);
        this.root = findViewById(R.id.root);
        applyActionBarStyle();
        SiteRoster.initializeIfNeeded(this);
        FaviconCache.migrateIfNeeded(this);
        Core.migrateCompletion(this);
        SiteRows.build(this);
        this.origKey = SiteRows.templateKeyListener(this);
        SiteRows.bindAll(this);
        InputFocus.applyImeActions(SiteViews.allEdits(this));
        BottomBar.buildAddRow(this);
        SiteAdder.centerIfEmpty(this);
        this.scrollView = findViewById(R.id.scroll);
        this.frameView = findViewById(R.id.frame);
        if (bundle == null) {
            LaunchTracker.countLaunch(this);
        }
        CompletionButton.build(this);
        this.titleText = EverydayApp.s(R.string.app_name);
        ThemeController.applyStored(this);
        LaunchTracker.scheduleAfterStart(this);
        this.root.requestFocus();
    }

    private static final int ACTION_TITLE_SP = 18;

    private void applyActionBarStyle() {
        if (getActionBar() != null) {
            SpannableString title = new SpannableString(EverydayApp.s(R.string.app_name));
            title.setSpan(new AbsoluteSizeSpan(ACTION_TITLE_SP, true), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            getActionBar().setTitle(title);
            if (!ThemeController.isDark(this)) {
                getActionBar().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.cream)));
            }
            getActionBar().setElevation(0.0f);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        CompletionGate.markStartIfReady(this);
        CompletionButton.repaint(this);
        this.browsers.expireIfOlderThan(System.currentTimeMillis(), BROWSER_TTL_MS);
        if (Core.isPaused(this)) {
            LogStore.append(this, LogEvent.PAUSE_ON, "");
        }
        Core.markDirty();
        Core.prefs(this).edit().putBoolean(Prefs.PAUSED, false).commit();
        SiteIcons.refreshMissingOnForeground(this);
        SilentRefresh.onForeground(this);
        Core.syncIfDirty(this);
        SiteIcons.refreshIconsIfChanged(this);
        SiteIcons.refreshEmptyIcons(this);
        notifFlow.onResume();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == OverflowPopup.TRIGGER_ITEM_ID) {
            OverflowPopup.showFromTrigger(this);
            return true;
        }
        if (MenuToggles.handle(this, menuItem) || MenuCommands.handle(this, menuItem)) {
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        notifFlow.onPermissionResult(requestCode);
    }

    public static final class BrowserEntry {
        final Drawable icon;
        final String label;
        final String pkg;

        BrowserEntry(String packageName, String displayLabel, Drawable displayIcon) {
            this.pkg = packageName;
            this.label = displayLabel;
            this.icon = displayIcon;
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        InputFocus.handleTouch(this, motionEvent);
        return super.dispatchTouchEvent(motionEvent);
    }
}
