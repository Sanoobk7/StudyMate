package com.khoi.studymate;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Shows the deadline notification when a reminder alarm fires. */
public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        long id = intent.getLongExtra(Reminders.EXTRA_ID, -1);
        Task t = Db.get(c).getTask(id);
        if (t == null || t.done) return;

        Reminders.ensureChannel(c);
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(c, Reminders.CHANNEL)
                .setSmallIcon(R.drawable.ic_bell)
                .setColor(c.getColor(R.color.primary))
                .setContentTitle("Deadline coming: " + t.title)
                .setContentText(t.dueText(System.currentTimeMillis()) + (t.subject == null || t.subject.isEmpty() ? "" : " · " + t.subject))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
        c.getSystemService(NotificationManager.class).notify((int) id, n);
    }
}
