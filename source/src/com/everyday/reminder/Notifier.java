package com.everyday.reminder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

/** Owns site notification channels, builds and posts site notifications, and removes them. */
final class Notifier {
    private static final String SITE_CHANNEL_PREFIX = "everyday_site";
    private static final String SITE_CHANNEL_SUFFIX = "_v1";
    private static final String SITE_CHANNEL_NAME_PREFIX = "Channel_";
    private static final String NOTIFICATION_SERVICE = "notification";
    private static final String REMINDER_CATEGORY = "reminder";
    private static final int REQUEST_CODE_SLOTS_PER_SITE = 10;
    private static final int OPEN_SLOT = 1;
    private static final int DONE_SLOT = 2;
    private static final int DISMISS_SLOT = 3;
    private static final String OPEN_DATA_PREFIX = "everyday://open/";
    private static final String DONE_DATA_PREFIX = "everyday://done/";
    private static final String DISMISS_DATA_PREFIX = "everyday://dismiss/";

    private Notifier() {
    }

    static String channelId(int site) {
        return SITE_CHANNEL_PREFIX + site + SITE_CHANNEL_SUFFIX;
    }

    static void ensureChannel(Context context, int site) {
        NotificationManager manager = notificationManager(context);
        if (manager.getNotificationChannel(channelId(site)) != null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                channelId(site), SITE_CHANNEL_NAME_PREFIX + site, NotificationManager.IMPORTANCE_HIGH);
        channel.setSound(null, null);
        channel.enableVibration(false);
        channel.enableLights(false);
        channel.setShowBadge(false);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        manager.createNotificationChannel(channel);
    }

    static void postSiteNotification(Context context, int site, SharedPreferences prefs) {
        notificationManager(context).notify(site, buildSiteNotification(context, site, prefs));
    }

    static void cancelSite(Context context, int site) {
        notificationManager(context).cancel(site);
    }

    static Notification buildSiteNotification(Context context, int site, SharedPreferences prefs) {
        String title = siteTitle(site, prefs);
        PendingIntent openIntent = openIntent(context, site);
        PendingIntent doneIntent = siteBroadcast(context, site, DONE_SLOT, Core.ACTION_DONE, DONE_DATA_PREFIX);
        PendingIntent dismissIntent = siteBroadcast(context, site, DISMISS_SLOT, Core.ACTION_DISMISSED, DISMISS_DATA_PREFIX);
        return new Notification.Builder(context, channelId(site))
                .setSmallIcon(R.drawable.ic_stat_everyday)
                .setContentTitle(title)
                .setDeleteIntent(dismissIntent)
                .setOngoing(true)
                .setAutoCancel(false)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(REMINDER_CATEGORY)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setGroup(SiteStore.groupKey(site))
                .setStyle(new Notification.DecoratedCustomViewStyle())
                .setCustomContentView(NotificationRows.createRow(context, title, openIntent, doneIntent))
                .build();
    }

    private static String siteTitle(int site, SharedPreferences prefs) {
        String title = prefs.getString(SiteStore.titleKey(site), "").trim();
        return title.isEmpty() ? Core.fallbackTitle() : title;
    }

    private static PendingIntent openIntent(Context context, int site) {
        Intent intent = new Intent(context, ActionActivity.class)
                .setData(Uri.parse(OPEN_DATA_PREFIX + site))
                .putExtra(Core.EXTRA_SITE, site)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, requestCode(site, OPEN_SLOT), intent, Constants.PI_FLAGS);
    }

    private static PendingIntent siteBroadcast(Context context, int site, int slot, String action, String dataPrefix) {
        Intent intent = new Intent(context, ActionReceiver.class)
                .setAction(action)
                .setData(Uri.parse(dataPrefix + site))
                .putExtra(Core.EXTRA_SITE, site);
        return PendingIntent.getBroadcast(context, requestCode(site, slot), intent, Constants.PI_FLAGS);
    }

    private static int requestCode(int site, int slot) {
        return site * REQUEST_CODE_SLOTS_PER_SITE + slot;
    }

    private static NotificationManager notificationManager(Context context) {
        return (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
    }
}
