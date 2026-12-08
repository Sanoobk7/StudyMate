package com.khoi.studymate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Local SQLite storage for tasks and focus sessions (no account or internet needed). */
public class Db extends SQLiteOpenHelper {

    private static final String NAME = "studymate.db";
    private static final int VERSION = 1;
    private static Db instance;

    public static synchronized Db get(Context c) {
        if (instance == null) instance = new Db(c.getApplicationContext());
        return instance;
    }

    private Db(Context c) {
        super(c, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, subject TEXT,"
                + " due INTEGER NOT NULL, remind_before INTEGER NOT NULL, done INTEGER NOT NULL DEFAULT 0, done_at INTEGER)");
        db.execSQL("CREATE TABLE sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, finished_at INTEGER NOT NULL, minutes INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS tasks");
        db.execSQL("DROP TABLE IF EXISTS sessions");
        onCreate(db);
    }

    public long addTask(Task t) {
        ContentValues v = new ContentValues();
        v.put("title", t.title);
        v.put("subject", t.subject);
        v.put("due", t.due);
        v.put("remind_before", t.remindBefore);
        v.put("done", 0);
        return getWritableDatabase().insert("tasks", null, v);
    }

    public void setDone(long id, boolean done) {
        ContentValues v = new ContentValues();
        v.put("done", done ? 1 : 0);
        if (done) v.put("done_at", System.currentTimeMillis());
        else v.putNull("done_at");
        getWritableDatabase().update("tasks", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteTask(long id) {
        getWritableDatabase().delete("tasks", "id=?", new String[]{String.valueOf(id)});
    }

    public Task getTask(long id) {
        try (Cursor c = getReadableDatabase().query("tasks", null, "id=?", new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? read(c) : null;
        }
    }

    /** Open tasks first (soonest deadline first), then completed ones. */
    public List<Task> allTasks() {
        List<Task> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("tasks", null, null, null, null, null, "done ASC, due ASC")) {
            while (c.moveToNext()) out.add(read(c));
        }
        return out;
    }

    public void addSession(int minutes) {
        ContentValues v = new ContentValues();
        v.put("finished_at", System.currentTimeMillis());
        v.put("minutes", minutes);
        getWritableDatabase().insert("sessions", null, v);
    }

    public int sessionsToday() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM sessions WHERE finished_at >= ?",
                new String[]{String.valueOf(startOfDay(0))})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** Completed tasks per day for the last 7 days (index 6 = today). */
    public int[] tasksPerDay() {
        int[] out = new int[7];
        for (int i = 0; i < 7; i++) {
            long from = startOfDay(i - 6), to = startOfDay(i - 5);
            try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM tasks WHERE done=1 AND done_at>=? AND done_at<?",
                    new String[]{String.valueOf(from), String.valueOf(to)})) {
                if (c.moveToFirst()) out[i] = c.getInt(0);
            }
        }
        return out;
    }

    /** Focus minutes per day for the last 7 days (index 6 = today). */
    public int[] focusPerDay() {
        int[] out = new int[7];
        for (int i = 0; i < 7; i++) {
            long from = startOfDay(i - 6), to = startOfDay(i - 5);
            try (Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(minutes),0) FROM sessions WHERE finished_at>=? AND finished_at<?",
                    new String[]{String.valueOf(from), String.valueOf(to)})) {
                if (c.moveToFirst()) out[i] = c.getInt(0);
            }
        }
        return out;
    }

    private int count(String sql, long... args) {
        String[] a = new String[args.length];
        for (int i = 0; i < args.length; i++) a[i] = String.valueOf(args[i]);
        try (Cursor c = getReadableDatabase().rawQuery(sql, a)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** Tasks completed today. */
    public int doneToday() {
        return count("SELECT COUNT(*) FROM tasks WHERE done=1 AND done_at>=?", startOfDay(0));
    }

    /** Open tasks that are due today or already overdue. */
    public int openDueByToday() {
        return count("SELECT COUNT(*) FROM tasks WHERE done=0 AND due<?", startOfDay(1));
    }

    /** Open tasks due within the next 24 hours. */
    public int dueSoon() {
        long now = System.currentTimeMillis();
        return count("SELECT COUNT(*) FROM tasks WHERE done=0 AND due>=? AND due<?", now, now + 86_400_000L);
    }

    public int focusMinutesToday() {
        return count("SELECT COALESCE(SUM(minutes),0) FROM sessions WHERE finished_at>=?", startOfDay(0));
    }

    /** Consecutive days (ending today, or yesterday if today is still empty) with at least one completed task or focus session. */
    public int streak() {
        int streak = 0;
        for (int d = 0; d < 366; d++) {
            long from = startOfDay(-d), to = startOfDay(-d + 1);
            int active = count("SELECT (SELECT COUNT(*) FROM tasks WHERE done=1 AND done_at>=? AND done_at<?)"
                    + " + (SELECT COUNT(*) FROM sessions WHERE finished_at>=? AND finished_at<?)", from, to, from, to);
            if (active > 0) streak++;
            else if (d > 0) break;
        }
        return streak;
    }

    static long startOfDay(int offsetDays) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DAY_OF_YEAR, offsetDays);
        return cal.getTimeInMillis();
    }

    private static Task read(Cursor c) {
        Task t = new Task();
        t.id = c.getLong(c.getColumnIndexOrThrow("id"));
        t.title = c.getString(c.getColumnIndexOrThrow("title"));
        t.subject = c.getString(c.getColumnIndexOrThrow("subject"));
        t.due = c.getLong(c.getColumnIndexOrThrow("due"));
        t.remindBefore = c.getLong(c.getColumnIndexOrThrow("remind_before"));
        t.done = c.getInt(c.getColumnIndexOrThrow("done")) == 1;
        return t;
    }
}
