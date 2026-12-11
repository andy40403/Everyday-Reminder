package com.everyday.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

/** Schedules, reschedules and cancels the midnight rollover and periodic backup alarms. */
final class Alarms {
    private static final int MIDNIGHT_REQUEST_CODE = 0;
    private static final int BACKUP_REQUEST_CODE = 1;
    private static final String LEGACY_BACKUP_ACTION = "com.everyday.reminder.BACKUP";
    private static final int EXACT_ALARM_MIN_SDK = 31;
    private static final int ALARM_TYPE = AlarmManager.RTC_WAKEUP;
    private static final String MODE_EXACT = "exact";
    private static final String MODE_INEXACT = "inexact";

    private Alarms() {
    }

    static void scheduleMidnight(Context context) {
        AlarmManager alarmManager = alarmManager(context);
        long triggerAt = nextMidnightMillis();
        PendingIntent intent = midnightIntent(context);
        if (canScheduleExact(alarmManager)) {
            try {
                alarmManager.setExactAndAllowWhileIdle(ALARM_TYPE, triggerAt, intent);
                recordMidnightMode(context, MODE_EXACT);
                return;
            } catch (SecurityException e) {
                // Exact scheduling was refused at runtime; fall back to an inexact alarm below.
            }
        }
        scheduleInexact(context, alarmManager, triggerAt, intent);
    }

    private static void scheduleInexact(Context context, AlarmManager alarmManager, long triggerAt, PendingIntent intent) {
        alarmManager.setAndAllowWhileIdle(ALARM_TYPE, triggerAt, intent);
        recordMidnightMode(context, MODE_INEXACT);
    }

    static void retireEnhancedBackup(Context context) {
        alarmManager(context).cancel(legacyBackupIntent(context));
        Core.prefs(context).edit().remove(Prefs.ENHANCED).commit();
    }

    static void cancelAll(Context context) {
        AlarmManager alarmManager = alarmManager(context);
        alarmManager.cancel(midnightIntent(context));
        alarmManager.cancel(legacyBackupIntent(context));
    }

    private static void recordMidnightMode(Context context, String mode) {
        SharedPreferences prefs = Core.prefs(context);
        if (mode.equals(prefs.getString(Prefs.MIDNIGHT_MODE, ""))) {
            return;
        }
        prefs.edit().putString(Prefs.MIDNIGHT_MODE, mode).commit();
        LogStore.append(context, midnightEvent(mode), "");
    }

    private static LogEvent midnightEvent(String mode) {
        return MODE_EXACT.equals(mode) ? LogEvent.MIDNIGHT_EXACT : LogEvent.MIDNIGHT_OTHER;
    }

    private static long nextMidnightMillis() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTimeInMillis();
    }

    private static boolean canScheduleExact(AlarmManager alarmManager) {
        return Build.VERSION.SDK_INT < EXACT_ALARM_MIN_SDK || alarmManager.canScheduleExactAlarms();
    }

    private static AlarmManager alarmManager(Context context) {
        return (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    private static PendingIntent midnightIntent(Context context) {
        Intent intent = new Intent(context, SyncReceiver.class).setAction(Core.ACTION_MIDNIGHT);
        return PendingIntent.getBroadcast(context, MIDNIGHT_REQUEST_CODE, intent, Constants.PI_FLAGS);
    }

    private static PendingIntent legacyBackupIntent(Context context) {
        Intent intent = new Intent(context, SyncReceiver.class).setAction(LEGACY_BACKUP_ACTION);
        return PendingIntent.getBroadcast(context, BACKUP_REQUEST_CODE, intent, Constants.PI_FLAGS);
    }

}
