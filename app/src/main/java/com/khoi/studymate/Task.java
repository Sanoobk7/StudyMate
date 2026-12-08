package com.khoi.studymate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** A homework task, assignment or exam with a deadline. */
public class Task {
    public long id;
    public String title;
    public String subject;
    public long due;          // epoch millis
    public long remindBefore; // millis before the deadline
    public boolean done;

    /** Human-friendly deadline text, e.g. "Due tomorrow, 20:00" or "Overdue by 2 days". */
    public String dueText(long now) {
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(due));
        long dayDiff = (Db.startOfDay(0) - startOf(due)) / 86_400_000L;
        if (done) return "Completed";
        if (due < now) {
            long d = Math.max(1, (now - due) / 86_400_000L);
            return due > Db.startOfDay(0) ? "Overdue today (" + time + ")" : "Overdue by " + d + (d == 1 ? " day" : " days");
        }
        if (dayDiff == 0) return "Due today, " + time;
        if (dayDiff == -1) return "Due tomorrow, " + time;
        String date = new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(new Date(due));
        return "Due " + date + ", " + time;
    }

    public boolean isUrgent(long now) {
        return !done && due - now < 86_400_000L;
    }

    private static long startOf(long millis) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(java.util.Calendar.HOUR_OF_DAY, 0);
        c.set(java.util.Calendar.MINUTE, 0);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
