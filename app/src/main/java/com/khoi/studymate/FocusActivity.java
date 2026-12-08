package com.khoi.studymate;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/** Pomodoro focus timer: 25 minutes of focus, then a 5-minute break. Four sessions make one cycle. */
public class FocusActivity extends Activity {

    static final int FOCUS_MIN = 25, BREAK_MIN = 5, CYCLE = 4;

    private RingView ring;
    private TextView clock, clockSub, headline, stats, segFocus, segBreak;
    private ImageButton btnStart;
    private LinearLayout dots;
    private CountDownTimer timer;
    private boolean onBreak = false, running = false;
    private long remaining = FOCUS_MIN * 60_000L;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_focus);
        Ui.edgeToEdge(this, findViewById(R.id.root));

        ring = findViewById(R.id.ring);
        clock = findViewById(R.id.clock);
        clockSub = findViewById(R.id.clockSub);
        headline = findViewById(R.id.headline);
        stats = findViewById(R.id.stats);
        dots = findViewById(R.id.dots);
        segFocus = findViewById(R.id.segFocus);
        segBreak = findViewById(R.id.segBreak);
        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            if (running) pause();
            else start();
        });
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            pause();
            remaining = total();
            render();
        });
        findViewById(R.id.btnSkip).setOnClickListener(v -> switchMode(!onBreak));
        segFocus.setOnClickListener(v -> { if (!running && onBreak) switchMode(false); });
        segBreak.setOnClickListener(v -> { if (!running && !onBreak) switchMode(true); });
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Nav.bind(this, Nav.FOCUS);
        render();
    }

    private long total() {
        return (onBreak ? BREAK_MIN : FOCUS_MIN) * 60_000L;
    }

    private void switchMode(boolean toBreak) {
        pause();
        onBreak = toBreak;
        remaining = total();
        render();
    }

    private void start() {
        running = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        timer = new CountDownTimer(remaining, 200) {
            @Override public void onTick(long left) {
                remaining = left;
                render();
            }

            @Override public void onFinish() {
                running = false;
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                if (!onBreak) Db.get(FocusActivity.this).addSession(FOCUS_MIN);
                Vibrator vib = getSystemService(Vibrator.class);
                if (vib != null && vib.hasVibrator()) vib.vibrate(VibrationEffect.createWaveform(new long[]{0, 180, 120, 180}, -1));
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

    private void render() {
        long s = (remaining + 999) / 1000;
        clock.setText(String.format(Locale.ENGLISH, "%02d:%02d", s / 60, s % 60));
        int color = getColor(onBreak ? R.color.success : R.color.primary);
        ring.setColor(color);
        ring.setProgressNow(1f - remaining / (float) total());
        Ui.setSegment(segFocus, !onBreak);
        Ui.setSegment(segBreak, onBreak);

        boolean fresh = remaining == total();
        if (onBreak) {
            headline.setText(running ? "Breathe. Stretch." : "Take a breather");
            clockSub.setText("break");
        } else {
            headline.setText(running ? "Stay with it" : fresh ? "Time to focus" : "Paused");
            clockSub.setText("of " + FOCUS_MIN + " minutes");
        }
        btnStart.setImageResource(running ? R.drawable.ic_pause : R.drawable.ic_play);
        btnStart.setContentDescription(running ? "Pause" : "Start");

        int today = Db.get(this).sessionsToday();
        int inCycle = today % CYCLE;
        if (dots.getChildCount() != CYCLE) {
            dots.removeAllViews();
            for (int i = 0; i < CYCLE; i++) {
                View d = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 10), Ui.dp(this, 10));
                lp.setMargins(Ui.dp(this, 5), 0, Ui.dp(this, 5), 0);
                dots.addView(d, lp);
            }
        }
        for (int i = 0; i < CYCLE; i++) {
            dots.getChildAt(i).setBackground(Ui.roundRect(this, getColor(i < inCycle ? R.color.primary : R.color.line), 5));
        }
        stats.setText(today == 0 ? "No sessions yet today"
                : today + (today == 1 ? " session" : " sessions") + " today · " + today * FOCUS_MIN + " min focused");
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}
