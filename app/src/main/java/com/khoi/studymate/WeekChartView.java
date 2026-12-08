package com.khoi.studymate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Simple 7-day bar chart (no external chart library). Index 6 is today. */
public class WeekChartView extends View {
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint value = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint();
    private final RectF r = new RectF();
    private int[] data = new int[7];

    public WeekChartView(Context c, AttributeSet a) {
        super(c, a);
        float d = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, 1, getResources().getDisplayMetrics());
        label.setColor(Color.parseColor("#6B7280"));
        label.setTextSize(12 * d);
        label.setTextAlign(Paint.Align.CENTER);
        value.setColor(Color.parseColor("#262626"));
        value.setTextSize(12 * d);
        value.setFakeBoldText(true);
        value.setTextAlign(Paint.Align.CENTER);
        grid.setColor(Color.parseColor("#D9DEE5"));
        grid.setStrokeWidth(2);
    }

    public void setData(int[] values, int color, String unit) {
        data = values;
        bar.setColor(color);
        invalidate();
    }

    static String dayLabel(int index) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, index - 6);
        return index == 6 ? "today" : new SimpleDateFormat("EEEE", Locale.getDefault()).format(c.getTime());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float bottom = h - label.getTextSize() - 12, top = value.getTextSize() + 8;
        int max = 1;
        for (int v : data) max = Math.max(max, v);
        canvas.drawLine(0, bottom, w, bottom, grid);
        float slot = w / 7f;
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -6);
        SimpleDateFormat f = new SimpleDateFormat("EEE", Locale.getDefault());
        for (int i = 0; i < 7; i++) {
            float bh = (bottom - top) * data[i] / max;
            float x = slot * i + slot * 0.2f;
            r.set(x, bottom - bh, x + slot * 0.6f, bottom);
            canvas.drawRoundRect(r, 10, 10, bar);
            canvas.drawText(String.valueOf(data[i]), r.centerX(), r.top - 6, value);
            canvas.drawText(i == 6 ? "Today" : f.format(c.getTime()), r.centerX(), h - 4, label);
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
    }
}
