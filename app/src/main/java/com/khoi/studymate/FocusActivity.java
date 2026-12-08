package com.khoi.studymate;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/** Pomodoro focus timer: 25 minutes of study followed by a 5-minute break. */
public class FocusActivity extends Activity {

    static final int FOCUS_MIN = 25, BREAK_MIN = 5;

    private RingView ring;
    private TextView clock, mode, sessions;
    private Button btnStart;
    private CountDownTimer timer;
    private boolean onBreak = false, running = false;
    private long remaining = FOCUS_MIN * 60_000L;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_focus);
        ring = findViewById(R.id.ring);
        clock = findViewById(R.id.clock);
        mode = findViewById(R.id.mode);
        sessions = findViewById(R.id.sessions);
        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> {
            if (running) pause();
            else start();
        });
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
        render();
    }

    private long total() {
        return (onBreak ? BREAK_MIN : FOCUS_MIN) * 60_000L;
    }

    private void start() {
        running = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        timer = new CountDownTimer(remaining, 250) {
            @Override public void onTick(long left) {
                remaining = left;
                render();
            }

            @Override public void onFinish() {
                running = false;
                if (!onBreak) {
                    Db.get(FocusActivity.this).addSession(FOCUS_MIN);
                    Toast.makeText(FocusActivity.this, "Great work! Take a 5-minute break.", Toast.LENGTH_LONG).show();
                }
                onBreak = !onBreak;
                remaining = total();
                render();
            }
        }.start();
        render();
    }

    private void pause() {
        running = false;
        if (timer != null) timer.cancel();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        render();
    }

    private void reset() {
        pause();
        onBreak = false;
        remaining = total();
        render();
    }

    private void render() {
        long s = (remaining + 999) / 1000;
        clock.setText(String.format(Locale.getDefault(), "%02d:%02d", s / 60, s % 60));
        mode.setText(onBreak ? "BREAK" : "FOCUS");
        ring.setColor(getColor(onBreak ? R.color.green : R.color.orange));
        ring.setProgress(1f - remaining / (float) total());
        btnStart.setText(running ? R.string.pause : R.string.start);
        int n = Db.get(this).sessionsToday();
        sessions.setText(n + (n == 1 ? " focus session" : " focus sessions") + " completed today · " + (n * FOCUS_MIN) + " min");
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}
