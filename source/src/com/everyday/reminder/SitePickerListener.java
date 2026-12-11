package com.everyday.reminder;

import android.app.Dialog;
import android.widget.EditText;

/** Applies the app picker's choice to a site after confirmation, and offers a short undo window. */
final class SitePickerListener implements AppPicker.Listener {

    private final MainActivity activity;

    SitePickerListener(MainActivity activity) {
        this.activity = activity;
    }

    @Override
    public void onApp(final int site, final String packageName, final String label, final Dialog picker) {
        confirmThen(site, picker, packageName, new Runnable() {
            @Override
            public void run() {
                applyApp(site, packageName, label);
            }
        });
    }

    @Override
    public void onNone(final int site, final Dialog picker) {
        if (!Core.isApp(activity, site)) {
            picker.dismiss();
            return;
        }
        confirmThen(site, picker, null, new Runnable() {
            @Override
            public void run() {
                applyNone(site);
            }
        });
    }

    private void confirmThen(final int site, final Dialog picker, final String packageName, final Runnable change) {
        if (isBlank(site)) {
            guardDuplicate(site, picker, packageName, change);
            return;
        }
        ConfirmOverwriteDialog.show(activity, new Runnable() {
            @Override
            public void run() {
                guardDuplicate(site, picker, packageName, change);
            }
        });
    }

    private void guardDuplicate(final int site, final Dialog picker, String packageName, final Runnable change) {
        if (packageName == null || !DuplicateTargets.appOnOtherSite(activity, site, packageName)) {
            applyAndOffer(site, picker, change);
            return;
        }
        ConfirmOverwriteDialog.show(activity, EverydayApp.s(R.string.str_already_in_site),
                EverydayApp.s(R.string.str_add_again), new Runnable() {
                    @Override
                    public void run() {
                        applyAndOffer(site, picker, change);
                    }
                });
    }

    @Override
    public boolean addingNewSite() {
        return false;
    }

    @Override
    public void onUrl(int site, Dialog picker) {
        picker.dismiss();
    }

    @Override
    public void onDelete(int site, Dialog picker) {
        picker.dismiss();
        SiteDeleter.begin(activity, site);
    }

    private void applyAndOffer(int site, Dialog picker, Runnable change) {
        boolean wasBlank = isBlank(site);
        activity.siteUndo.capture(site);
        change.run();
        DuplicateTargets.warn(activity, site);
        picker.dismiss();
        if (!wasBlank) {
            activity.siteUndo.offer();
        }
    }

    private boolean isBlank(int site) {
        String url = Core.prefs(activity).getString(SiteStore.urlKey(site), "");
        return url.trim().isEmpty() && SiteFields.titleFieldFor(activity, site).getText().toString().trim().isEmpty();
    }

    void applyApp(int site, String packageName, String label) {
        Core.prefs(activity).edit()
                .putString(SiteStore.urlKey(site), packageName)
                .putBoolean(SiteStore.appKey(site), true)
                .commit();
        SiteFields.titleFieldFor(activity, site).setText(label);
        CompletionGate.markStartIfReady(activity);
        refreshSite(site);
    }

    void applyNone(int site) {
        String label = Core.labelFor(activity, Core.prefs(activity).getString(SiteStore.urlKey(site), ""));
        EditText title = SiteFields.titleFieldFor(activity, site);
        if (title.getText().toString().trim().equals(label)) {
            title.setText("");
        }
        Core.prefs(activity).edit()
                .putString(SiteStore.urlKey(site), "")
                .putBoolean(SiteStore.appKey(site), false)
                .commit();
        CompletionGate.markStartIfReady(activity);
        refreshSite(site);
    }

    void refreshSite(int site) {
        SiteFields.applyUrlDisplay(activity, site);
        SiteIcons.refreshSiteIfChanged(activity, site);
        Core.syncSite(activity, site);
    }
}
