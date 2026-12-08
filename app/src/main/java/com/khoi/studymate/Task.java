package com.khoi.studymate;

import java.text.SimpleDateFormat;
import java.util.Calendar;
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

    static final long DAY = 86_400_000L;

    /** 0 = overdue, 1 = today, 2 = tomorrow, 3 = later, 4 = done. Used for sections and colours. */
    public int bucket(long now) {
        if (done) return 4;
        if (due < now) return 0;
        long d = daysFromToday(due);
        return d == 0 ? 1 : d == 1 ? 2 : 3;
    }

    /** Short, friendly deadline text, e.g. "Today · 20:00", "Tomorrow · 08:00", "Overdue · 2 days". */
    public String dueText(long now) {
        String time = new SimpleDateFormat("HH:mm", Locale.ENGLISH).format(new Date(due));
        switch (bucket(now)) {
            case 0: {
                long late = now - due;
                if (late < 3_600_000L) return "Overdue · " + Math.max(1, late / 60_000L) + " min";
                if (late < DAY) return "Overdue · " + (late / 3_600_000L) + " h";
                long d = late / DAY;
                return "Overdue · " + d + (d == 1 ? " day" : " days");
            }
            case 1: {
                long left = due - now;
                if (left < 3_600_000L) return "Due in " + Math.max(1, left / 60_000L) + " min";
                return "Today · " + time;
            }
            case 2: return "Tomorrow · " + time;
            case 3: return new SimpleDateFormat("EEE d MMM", Locale.ENGLISH).format(new Date(due)) + " · " + time;
            default: return "Completed";
        }
    }

    static long daysFromToday(long millis) {
        return Math.round((startOf(millis) - Db.startOfDay(0)) / (double) DAY);
    }

    static long startOf(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
