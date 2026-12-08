package com.khoi.studymate;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/** Weekly progress: completed tasks and focus minutes for the last 7 days. */
public class ProgressActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_progress);

        int[] tasks = Db.get(this).tasksPerDay();
        int[] focus = Db.get(this).focusPerDay();
        int sumTasks = 0, sumFocus = 0, bestDay = 0;
        for (int i = 0; i < 7; i++) {
            sumTasks += tasks[i];
            sumFocus += focus[i];
            if (focus[i] > focus[bestDay]) bestDay = i;
        }
        ((TextView) findViewById(R.id.statTasks)).setText(String.valueOf(sumTasks));
        ((TextView) findViewById(R.id.statFocus)).setText(String.valueOf(sumFocus));

        WeekChartView ct = findViewById(R.id.chartTasks);
        ct.setData(tasks, getColor(R.color.green), "");
        WeekChartView cf = findViewById(R.id.chartFocus);
        cf.setData(focus, getColor(R.color.orange), "");

        String insight;
        if (sumTasks == 0 && sumFocus == 0) {
            insight = "Complete a task or a focus session to start building your weekly chart.";
        } else {
            insight = "This week you finished " + sumTasks + (sumTasks == 1 ? " task" : " tasks") + " and focused for "
                    + sumFocus + " minutes (" + (sumFocus / FocusActivity.FOCUS_MIN) + " Pomodoro sessions). Your most focused day was "
                    + WeekChartView.dayLabel(bestDay) + ".";
        }
        ((TextView) findViewById(R.id.insight)).setText(insight);
    }
}
