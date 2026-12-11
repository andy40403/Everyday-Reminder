package com.everyday.reminder;

import android.app.Dialog;

/** Notification-permission flow: first-launch hint, blocked-state dialog, and permission results. */
final class NotifFlow {
    private final MainActivity activity;
    private boolean firstLaunch;
    private Dialog notifDialog;
    private Dialog notifHintDialog;

    NotifFlow(MainActivity activity) {
        this.activity = activity;
    }

    void setFirstLaunch(boolean firstLaunch) {
        this.firstLaunch = firstLaunch;
    }

    void onResume() {
        boolean wasFirstLaunch = this.firstLaunch;
        this.firstLaunch = false;
        if (!NotifPermission.isBlocked(activity)) {
            dismissNotifDialog();
        } else if (wasFirstLaunch && NotifPermission.canRequest(activity)) {
            showHintAndRequest();
        } else if (!wasFirstLaunch && !isNotifDialogShowing() && !isHintShowing()) {
            showNotifDialog();
        }
    }

    void onPermissionResult(int requestCode) {
        if (requestCode != NotifPermissionRequest.REQUEST_CODE) {
            return;
        }
        NotifPermission.recordDenial(activity);
        CompletionGate.markStartIfReady(activity);
        if (isHintShowing()) {
            notifHintDialog.dismiss();
        }
        if (NotifPermission.isBlocked(activity)) {
            showNotifDialog();
        } else {
            dismissNotifDialog();
        }
    }

    private boolean isHintShowing() {
        return notifHintDialog != null && notifHintDialog.isShowing();
    }

    private void showHintAndRequest() {
        notifHintDialog = NotifHintDialog.show(activity);
        NotifPermissionRequest.request(activity);
    }

    private boolean isNotifDialogShowing() {
        return notifDialog != null && notifDialog.isShowing();
    }

    private void dismissNotifDialog() {
        if (isNotifDialogShowing()) {
            notifDialog.dismiss();
        }
    }

    private void showNotifDialog() {
        dismissNotifDialog();
        notifDialog = NotifPermissionDialog.show(activity);
    }
}
