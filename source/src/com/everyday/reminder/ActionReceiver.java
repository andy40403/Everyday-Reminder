package com.everyday.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class ActionReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if ("com.everyday.reminder.DISMISSED".equals(intent.getAction())) {
            boolean z = Core.renotifyOn(context) && Core.canRenotify() && !Core.isPaused(context);
            int intExtra = intent.getIntExtra("site", 0);
            if (z) {
                LogStore.append(context, LogEvent.DISMISS_RENOTIFY, Core.siteLabel(context, intExtra));
            } else {
                LogStore.append(context, LogEvent.DISMISS_SILENT, String.valueOf(intExtra));
            }
            if (z) {
                Core.syncSite(context, intent.getIntExtra("site", 0));
                return;
            }
            return;
        }
        SiteCompletion.completeOnly(context, intent.getIntExtra("site", 0));
    }
}
