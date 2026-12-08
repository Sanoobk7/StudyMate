package com.khoi.studymate;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/** Weekly progress: key numbers, two 7-day charts and a short insight. */
public class ProgressActivity extends Activity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_progress);
        Ui.edgeToEdge(this, findViewById(R.id.root));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Nav.bind(this, Nav.PROGRESS);
        Db db = Db.get(this);
        int[] tasks = db.tasksPerDay();
        int[] focus = db.focusPerDay();
        int sumTasks = 0, sumFocus = 0, bestDay = 0, activeDays = 0;
        for (int i = 0; i < 7; i++) {
            sumTasks += tasks[i];
            sumFocus += focus[i];
            if (focus[i] + tasks[i] * 25 > focus[bestDay] + tasks[bestDay] * 25) bestDay = i;
            if (focus[i] > 0 || tasks[i] > 0) activeDays++;
        }
        int streak = db.streak();

        stat(R.id.statTasks, R.drawable.ic_done_all, String.valueOf(sumTasks), sumTasks == 1 ? "task done" : "tasks done");
        stat(R.id.statFocus, R.drawable.ic_timer, hours(sumFocus), "focused");
        stat(R.id.statStreak, R.drawable.ic_flame, String.valueOf(streak), streak == 1 ? "day streak" : "day streak");
        ((ImageView) findViewById(R.id.statFocus).findViewById(R.id.statIcon)).setImageTintList(
                android.content.res.ColorStateList.valueOf(getColor(R.color.primary)));

        WeekChartView ct = findViewById(R.id.chartTasks);
        ct.setData(tasks, getColor(R.color.success));
        WeekChartView cf = findViewById(R.id.chartFocus);
        cf.setData(focus, getColor(R.color.primary));
        ((TextView) findViewById(R.id.tasksSub)).setText(String.format(java.util.Locale.ENGLISH, "%.1f per day on average", sumTasks / 7f));
        ((TextView) findViewById(R.id.focusSub)).setText(sumFocus / FocusActivity.FOCUS_MIN + " Pomodoro sessions this week");

        String insight;
        if (sumTasks == 0 && sumFocus == 0) {
            insight = "Your week starts here. Finish a task or run one 25-minute focus session and your charts will come to life.";
        } else if (activeDays >= 5) {
            insight = "Great consistency – you studied on " + activeDays + " of the last 7 days. " + WeekChartView.dayLabel(bestDay)
                    + " was your strongest day.";
        } else {
            insight = "You were active on " + activeDays + (activeDays == 1 ? " day" : " days") + " this week, and "
                    + WeekChartView.dayLabel(bestDay) + " was your strongest. Try one short focus session a day to build a streak.";
        }
        ((TextView) findViewById(R.id.insight)).setText(insight);
    }

    private void stat(int id, int icon, String value, String label) {
        View card = findViewById(id);
        ((ImageView) card.findViewById(R.id.statIcon)).setImageResource(icon);
        ((TextView) card.findViewById(R.id.statValue)).setText(value);
        ((TextView) card.findViewById(R.id.statLabel)).setText(label);
    }

    private static String hours(int minutes) {
        if (minutes < 60) return minutes + "m";
        return (minutes / 60) + "h" + (minutes % 60 == 0 ? "" : " " + (minutes % 60) + "m");
    }
}
