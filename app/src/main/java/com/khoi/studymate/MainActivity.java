package com.khoi.studymate;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Home screen: list of upcoming deadlines and entry points to the timer and the weekly chart. */
public class MainActivity extends Activity {

    private final List<Task> tasks = new ArrayList<>();
    private TaskAdapter adapter;
    private TextView summary, empty;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        summary = findViewById(R.id.summary);
        empty = findViewById(R.id.empty);
        ListView list = findViewById(R.id.list);
        adapter = new TaskAdapter();
        list.setAdapter(adapter);
        list.setOnItemLongClickListener((parent, view, pos, id) -> {
            Task t = tasks.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle("Delete task?")
                    .setMessage(t.title)
                    .setPositiveButton("Delete", (d, w) -> {
                        Reminders.cancel(this, t.id);
                        Db.get(this).deleteTask(t.id);
                        reload();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        findViewById(R.id.btnAdd).setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
        findViewById(R.id.btnFocus).setOnClickListener(v -> startActivity(new Intent(this, FocusActivity.class)));
        findViewById(R.id.btnProgress).setOnClickListener(v -> startActivity(new Intent(this, ProgressActivity.class)));

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        tasks.clear();
        tasks.addAll(Db.get(this).allTasks());
        adapter.notifyDataSetChanged();
        empty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        long now = System.currentTimeMillis();
        int open = 0, urgent = 0;
        for (Task t : tasks) {
            if (!t.done) open++;
            if (t.isUrgent(now)) urgent++;
        }
        summary.setText(open == 0 ? getString(R.string.tagline)
                : open + (open == 1 ? " task to do" : " tasks to do") + (urgent > 0 ? " · " + urgent + " due within 24 h" : ""));
    }

    private class TaskAdapter extends BaseAdapter {
        @Override public int getCount() { return tasks.size(); }
        @Override public Object getItem(int i) { return tasks.get(i); }
        @Override public long getItemId(int i) { return tasks.get(i).id; }

        @Override
        public View getView(int pos, View v, ViewGroup parent) {
            if (v == null) v = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_task, parent, false);
            Task t = tasks.get(pos);
            long now = System.currentTimeMillis();
            TextView title = v.findViewById(R.id.title);
            TextView due = v.findViewById(R.id.due);
            TextView subject = v.findViewById(R.id.subject);
            CheckBox done = v.findViewById(R.id.done);

            title.setText(t.title);
            title.setAlpha(t.done ? 0.45f : 1f);
            title.setPaintFlags(t.done ? title.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                    : title.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            due.setText(t.dueText(now));
            due.setTextColor(getColor(t.done ? R.color.green : t.isUrgent(now) ? R.color.red : R.color.muted));
            subject.setText(t.subject == null || t.subject.isEmpty() ? "General" : t.subject);

            done.setOnCheckedChangeListener(null);
            done.setChecked(t.done);
            done.setOnCheckedChangeListener((b, checked) -> {
                Db.get(MainActivity.this).setDone(t.id, checked);
                if (checked) Reminders.cancel(MainActivity.this, t.id);
                else Reminders.schedule(MainActivity.this, t);
                reload();
            });
            return v;
        }
    }
}
