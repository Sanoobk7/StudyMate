package com.khoi.studymate;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Add a task: title, subject chips, quick deadline chips, reminder segment. */
public class AddTaskActivity extends Activity {

    private static final long HOUR = 3_600_000L;
    private static final String[] QUICK = {"Today", "Tomorrow", "In 3 days", "Next week", "Pick a date…"};

    private final Calendar due = Calendar.getInstance();
    private final List<TextView> subjectChips = new ArrayList<>();
    private final List<TextView> dueChips = new ArrayList<>();
    private String subject = "";
    private long remindBefore = 24 * HOUR;

    private EditText inTitle;
    private TextView dueDate, dueTime, remindHint, seg1h, seg1d, seg2d;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_add_task);
        Ui.edgeToEdge(this, findViewById(R.id.root));

        inTitle = findViewById(R.id.inTitle);
        dueDate = findViewById(R.id.dueDate);
        dueTime = findViewById(R.id.dueTime);
        remindHint = findViewById(R.id.remindHint);
        btnSave = findViewById(R.id.btnSave);
        seg1h = findViewById(R.id.seg1h);
        seg1d = findViewById(R.id.seg1d);
        seg2d = findViewById(R.id.seg2d);

        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        LinearLayout subjects = findViewById(R.id.subjects);
        for (String s : Ui.SUBJECTS) {
            TextView chip = chip(subjects, s);
            chip.setOnClickListener(v -> {
                subject = subject.equals(s) ? "" : s;
                refresh();
            });
            subjectChips.add(chip);
        }

        LinearLayout quick = findViewById(R.id.dueChips);
        for (int i = 0; i < QUICK.length; i++) {
            final int q = i;
            TextView chip = chip(quick, QUICK[i]);
            chip.setOnClickListener(v -> pickQuick(q));
            dueChips.add(chip);
        }

        dueDate.setOnClickListener(v -> pickDate());
        dueTime.setOnClickListener(v -> new TimePickerDialog(this, (p, h, m) -> {
            due.set(Calendar.HOUR_OF_DAY, h);
            due.set(Calendar.MINUTE, m);
            refresh();
        }, due.get(Calendar.HOUR_OF_DAY), due.get(Calendar.MINUTE), true).show());

        seg1h.setOnClickListener(v -> { remindBefore = HOUR; refresh(); });
        seg1d.setOnClickListener(v -> { remindBefore = 24 * HOUR; refresh(); });
        seg2d.setOnClickListener(v -> { remindBefore = 48 * HOUR; refresh(); });

        inTitle.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { btnSave.setEnabled(s.toString().trim().length() > 0); }
        });
        btnSave.setEnabled(false);
        btnSave.setOnClickListener(v -> save());

        pickQuick(1); // default: tomorrow 20:00
        inTitle.requestFocus();
        inTitle.postDelayed(() -> getSystemService(InputMethodManager.class).showSoftInput(inTitle, 0), 250);
    }

    private TextView chip(LinearLayout parent, String text) {
        TextView chip = (TextView) LayoutInflater.from(this).inflate(R.layout.chip, parent, false);
        chip.setText(text);
        parent.addView(chip);
        return chip;
    }

    private void pickQuick(int q) {
        Calendar now = Calendar.getInstance();
        due.setTimeInMillis(now.getTimeInMillis());
        due.set(Calendar.SECOND, 0);
        due.set(Calendar.MILLISECOND, 0);
        switch (q) {
            case 0:
                due.set(Calendar.HOUR_OF_DAY, 20);
                due.set(Calendar.MINUTE, 0);
                if (due.getTimeInMillis() <= now.getTimeInMillis() + HOUR) { // too late for 20:00: in 2 hours
                    due.setTimeInMillis(now.getTimeInMillis() + 2 * HOUR);
                    due.set(Calendar.MINUTE, 0);
                }
                break;
            case 1: due.add(Calendar.DAY_OF_YEAR, 1); due.set(Calendar.HOUR_OF_DAY, 20); due.set(Calendar.MINUTE, 0); break;
            case 2: due.add(Calendar.DAY_OF_YEAR, 3); due.set(Calendar.HOUR_OF_DAY, 20); due.set(Calendar.MINUTE, 0); break;
            case 3: due.add(Calendar.DAY_OF_YEAR, 7); due.set(Calendar.HOUR_OF_DAY, 20); due.set(Calendar.MINUTE, 0); break;
            default: due.add(Calendar.DAY_OF_YEAR, 1); due.set(Calendar.HOUR_OF_DAY, 20); due.set(Calendar.MINUTE, 0); pickDate(); break;
        }
        refresh();
    }

    private void pickDate() {
        DatePickerDialog d = new DatePickerDialog(this, (p, y, m, day) -> {
            due.set(y, m, day);
            refresh();
        }, due.get(Calendar.YEAR), due.get(Calendar.MONTH), due.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        d.show();
    }

    private void refresh() {
        for (int i = 0; i < subjectChips.size(); i++) Ui.setChip(subjectChips.get(i), Ui.SUBJECTS[i].equals(subject));

        long days = Task.daysFromToday(due.getTimeInMillis());
        int quick = days == 0 ? 0 : days == 1 ? 1 : days == 3 ? 2 : days == 7 ? 3 : 4;
        for (int i = 0; i < dueChips.size(); i++) Ui.setChip(dueChips.get(i), i == quick);

        String day = new SimpleDateFormat("EEE d MMM", Locale.ENGLISH).format(due.getTime());
        dueDate.setText(days == 0 ? "Today, " + day : days == 1 ? "Tomorrow, " + day : day);
        dueTime.setText(new SimpleDateFormat("HH:mm", Locale.ENGLISH).format(due.getTime()));

        Ui.setSegment(seg1h, remindBefore == HOUR);
        Ui.setSegment(seg1d, remindBefore == 24 * HOUR);
        Ui.setSegment(seg2d, remindBefore == 48 * HOUR);

        long at = due.getTimeInMillis() - remindBefore;
        remindHint.setText(at <= System.currentTimeMillis() ? "We’ll remind you right away – the deadline is close"
                : "We’ll remind you on " + new SimpleDateFormat("EEE d MMM 'at' HH:mm", Locale.ENGLISH).format(at));
    }

    private void save() {
        String title = inTitle.getText().toString().trim();
        if (title.isEmpty()) return;
        if (due.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, "Pick a deadline in the future", Toast.LENGTH_SHORT).show();
            return;
        }
        Task t = new Task();
        t.title = title;
        t.subject = subject.isEmpty() ? "Other" : subject;
        t.due = due.getTimeInMillis();
        t.remindBefore = remindBefore;
        t.id = Db.get(this).addTask(t);
        Reminders.schedule(this, t);
        Toast.makeText(this, "Saved – we’ll remind you", Toast.LENGTH_SHORT).show();
        finish();
    }
}
