package com.khoi.studymate;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Form to add a task with a deadline and a reminder. */
public class AddTaskActivity extends Activity {

    private final Calendar due = Calendar.getInstance();
    private Button btnDate, btnTime;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_add_task);

        // default deadline: tomorrow at 20:00
        due.add(Calendar.DAY_OF_YEAR, 1);
        due.set(Calendar.HOUR_OF_DAY, 20);
        due.set(Calendar.MINUTE, 0);
        due.set(Calendar.SECOND, 0);

        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        refreshButtons();

        btnDate.setOnClickListener(v -> new DatePickerDialog(this, (p, y, m, d) -> {
            due.set(y, m, d);
            refreshButtons();
        }, due.get(Calendar.YEAR), due.get(Calendar.MONTH), due.get(Calendar.DAY_OF_MONTH)).show());

        btnTime.setOnClickListener(v -> new TimePickerDialog(this, (p, h, min) -> {
            due.set(Calendar.HOUR_OF_DAY, h);
            due.set(Calendar.MINUTE, min);
            refreshButtons();
        }, due.get(Calendar.HOUR_OF_DAY), due.get(Calendar.MINUTE), true).show());

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void refreshButtons() {
        btnDate.setText(new SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(due.getTime()));
        btnTime.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(due.getTime()));
    }

    private void save() {
        EditText inTitle = findViewById(R.id.inTitle);
        String title = inTitle.getText().toString().trim();
        if (title.isEmpty()) {
            inTitle.setError("Please enter a title");
            return;
        }
        if (due.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, "The deadline must be in the future", Toast.LENGTH_SHORT).show();
            return;
        }
        Task t = new Task();
        t.title = title;
        t.subject = ((EditText) findViewById(R.id.inSubject)).getText().toString().trim();
        t.due = due.getTimeInMillis();
        int checked = ((RadioGroup) findViewById(R.id.remind)).getCheckedRadioButtonId();
        long hour = 3_600_000L;
        t.remindBefore = checked == R.id.r1h ? hour : checked == R.id.r2d ? 48 * hour : 24 * hour;
        t.id = Db.get(this).addTask(t);
        Reminders.schedule(this, t);
        Toast.makeText(this, "Task saved – reminder set", Toast.LENGTH_SHORT).show();
        finish();
    }
}
