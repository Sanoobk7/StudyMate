package com.khoi.studymate;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Schedules and cancels deadline reminders with AlarmManager. */
public final class Reminders {
    static final String CHANNEL = "deadlines";
    static final String EXTRA_ID = "task_id";

    private Reminders() {}

    static void schedule(Context c, Task t) {
        long at = t.due - t.remindBefore;
        if (at <= System.currentTimeMillis()) at = System.currentTimeMillis() + 5_000; // too close: remind right away
        AlarmManager am = c.getSystemService(AlarmManager.class);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(c, t.id));
    }

    static void cancel(Context c, long taskId) {
        c.getSystemService(AlarmManager.class).cancel(pending(c, taskId));
    }

    static void ensureChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, c.getString(R.string.channel_name),
                    NotificationManager.IMPORTANCE_HIGH));
        }
    }

    private static PendingIntent pending(Context c, long taskId) {
        Intent i = new Intent(c, ReminderReceiver.class).putExtra(EXTRA_ID, taskId);
        return PendingIntent.getBroadcast(c, (int) taskId, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
