package com.khoi.studymate;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Home: greeting, today summary, filter chips and the deadline list grouped into sections. */
public class MainActivity extends Activity {

    private static final int ALL = 0, TODAY = 1, UPCOMING = 2, DONE = 3;
    private static final String[] SECTION_NAMES = {"Overdue", "Today", "Tomorrow", "Later", "Completed"};

    private final List<Object> rows = new ArrayList<>(); // String = section header, Task = task
    private final RowAdapter adapter = new RowAdapter();
    private int filter = ALL;

    private TextView date, greeting, sumMain, sumSub, sumPct, emptyTitle, emptyBody;
    private RingView sumRing;
    private TextView[] chips;
    private View empty;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        Ui.edgeToEdge(this, findViewById(R.id.root));
        Nav.bind(this, Nav.TASKS);

        ListView list = findViewById(R.id.list);
        View header = LayoutInflater.from(this).inflate(R.layout.header_home, list, false);
        empty = LayoutInflater.from(this).inflate(R.layout.empty_home, list, false);
        list.addHeaderView(header, null, false);
        list.addFooterView(empty, null, false);
        list.setAdapter(adapter);

        date = header.findViewById(R.id.date);
        greeting = header.findViewById(R.id.greeting);
        sumMain = header.findViewById(R.id.sumMain);
        sumSub = header.findViewById(R.id.sumSub);
        sumPct = header.findViewById(R.id.sumPct);
        sumRing = header.findViewById(R.id.sumRing);
        sumRing.setColors(0x40FFFFFF, 0xFFFFFFFF);
        sumRing.setStrokeDp(7);
        emptyTitle = empty.findViewById(R.id.emptyTitle);
        emptyBody = empty.findViewById(R.id.emptyBody);

        chips = new TextView[]{header.findViewById(R.id.fAll), header.findViewById(R.id.fToday),
                header.findViewById(R.id.fUpcoming), header.findViewById(R.id.fDone)};
        for (int i = 0; i < chips.length; i++) {
            final int f = i;
            chips[i].setOnClickListener(v -> {
                filter = f;
                reload();
            });
        }

        findViewById(R.id.fab).setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Nav.bind(this, Nav.TASKS);
        reload();
    }

    private void reload() {
        long now = System.currentTimeMillis();
        Db db = Db.get(this);
        List<Task> all = db.allTasks();

        // header texts
        date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(new Date(now)));
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        greeting.setText(hour < 5 ? "Still up?" : hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening");

        int doneToday = db.doneToday(), open = db.openDueByToday(), total = doneToday + open;
        int focus = db.focusMinutesToday(), soon = db.dueSoon();
        if (total == 0) {
            sumMain.setText("Nothing due today");
            sumRing.setProgress(focus > 0 ? Math.min(1f, focus / 50f) : 0f);
            sumPct.setText(focus > 0 ? focus + "'" : "–");
        } else {
            sumMain.setText(doneToday + " of " + total + " done");
            sumRing.setProgress(doneToday / (float) total);
            sumPct.setText(Math.round(100f * doneToday / total) + "%");
        }
        sumSub.setText((soon == 0 ? "Nothing due in 24 h" : soon + " due in 24 h") + " · " + focus + " min focused");

        for (int i = 0; i < chips.length; i++) Ui.setChip(chips[i], i == filter);

        // rows grouped by section
        rows.clear();
        List<List<Task>> buckets = new ArrayList<>();
        for (int i = 0; i < 5; i++) buckets.add(new ArrayList<>());
        for (Task t : all) buckets.get(t.bucket(now)).add(t);
        for (int b = 0; b < 5; b++) {
            boolean show;
            switch (filter) {
                case TODAY: show = b == 0 || b == 1; break;
                case UPCOMING: show = b == 2 || b == 3; break;
                case DONE: show = b == 4; break;
                default: show = true;
            }
            if (!show || buckets.get(b).isEmpty()) continue;
            rows.add(SECTION_NAMES[b] + " · " + buckets.get(b).size());
            rows.addAll(buckets.get(b));
        }
        adapter.notifyDataSetChanged();

        empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        if (all.isEmpty()) {
            emptyTitle.setText("Let’s plan your week");
            emptyBody.setText("Tap + to add your first deadline. StudyMate will remind you before it is due.");
        } else if (filter == DONE) {
            emptyTitle.setText("Nothing completed yet");
            emptyBody.setText("Tick a task when you finish it and it will appear here.");
        } else {
            emptyTitle.setText("All clear");
            emptyBody.setText(filter == TODAY ? "Nothing due today. A good moment for a focus session."
                    : "No upcoming deadlines. Enjoy the free time.");
        }
        empty.setPadding(empty.getPaddingLeft(), empty.getPaddingTop(), empty.getPaddingRight(),
                rows.isEmpty() ? Ui.dp(this, 48) : 0);
    }

    private void toggle(Task t, View v) {
        v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
        boolean nowDone = !t.done;
        Db.get(this).setDone(t.id, nowDone);
        if (nowDone) Reminders.cancel(this, t.id);
        else Reminders.schedule(this, t);
        if (nowDone) Toast.makeText(this, "Nice work! “" + t.title + "” is done.", Toast.LENGTH_SHORT).show();
        reload();
    }

    private void confirmDelete(Task t) {
        new AlertDialog.Builder(this)
                .setTitle("Delete this task?")
                .setMessage(t.title)
                .setPositiveButton("Delete", (d, w) -> {
                    Reminders.cancel(this, t.id);
                    Db.get(this).deleteTask(t.id);
                    reload();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private class RowAdapter extends BaseAdapter {
        @Override public int getCount() { return rows.size(); }
        @Override public Object getItem(int i) { return rows.get(i); }
        @Override public long getItemId(int i) { return i; }
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int i) { return rows.get(i) instanceof String ? 0 : 1; }
        @Override public boolean isEnabled(int i) { return false; }

        @Override
        public View getView(int pos, View v, ViewGroup parent) {
            Object row = rows.get(pos);
            if (row instanceof String) {
                if (v == null) v = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_section, parent, false);
                ((TextView) v).setText((String) row);
                return v;
            }
            if (v == null) v = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_task, parent, false);
            Task t = (Task) row;
            long now = System.currentTimeMillis();
            int bucket = t.bucket(now);
            int subjColor = Ui.subjectColor(t.subject);

            TextView title = v.findViewById(R.id.title);
            title.setText(t.title);
            title.setAlpha(t.done ? 0.5f : 1f);
            title.setPaintFlags(t.done ? title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                    : title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);

            TextView due = v.findViewById(R.id.due);
            due.setText(t.dueText(now));
            due.setTextColor(getColor(bucket == 0 ? R.color.danger : bucket == 1 ? R.color.accent : bucket == 4 ? R.color.success : R.color.muted));

            TextView subject = v.findViewById(R.id.subject);
            subject.setText(t.subject == null || t.subject.isEmpty() ? "Other" : t.subject);
            subject.setTextColor(subjColor);
            subject.setBackground(Ui.softPill(MainActivity.this, subjColor));

            v.findViewById(R.id.accent).setBackground(Ui.roundRect(MainActivity.this, t.done ? getColor(R.color.line) : subjColor, 2));

            ImageView check = v.findViewById(R.id.check);
            check.setImageResource(t.done ? R.drawable.check_on : R.drawable.check_off);
            check.setOnClickListener(c -> toggle(t, c));

            View card = v.findViewById(R.id.card);
            card.setOnClickListener(c -> toggle(t, check));
            card.setOnLongClickListener(c -> {
                confirmDelete(t);
                return true;
            });
            return v;
        }
    }
}
