package com.khoi.studymate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Minimal 7-day bar chart drawn on a Canvas (no chart library). Index 6 is today and is highlighted. */
public class WeekChartView extends View {
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barSoft = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelToday = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint value = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private int[] data = new int[7];

    public WeekChartView(Context c, AttributeSet a) {
        super(c, a);
        float sp = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 1, getResources().getDisplayMetrics());
        label.setColor(c.getColor(R.color.muted));
        label.setTextSize(12 * sp);
        label.setTextAlign(Paint.Align.CENTER);
        labelToday.set(label);
        labelToday.setColor(c.getColor(R.color.ink));
        labelToday.setFakeBoldText(true);
        value.setColor(c.getColor(R.color.ink));
        value.setTextSize(12 * sp);
        value.setFakeBoldText(true);
        value.setTextAlign(Paint.Align.CENTER);
        grid.setColor(c.getColor(R.color.line));
        grid.setStrokeWidth(getResources().getDisplayMetrics().density);
        grid.setPathEffect(new android.graphics.DashPathEffect(new float[]{8, 8}, 0));
        setData(new int[7], c.getColor(R.color.primary));
    }

    public void setData(int[] values, int color) {
        data = values;
        bar.setColor(color);
        barSoft.setColor(Color.argb(90, Color.red(color), Color.green(color), Color.blue(color)));
        invalidate();
    }

    static String dayLabel(int index) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, index - 6);
        return index == 6 ? "Today" : new SimpleDateFormat("EEEE", Locale.ENGLISH).format(c.getTime());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth(), h = getHeight();
        float bottom = h - label.getTextSize() - 10 * d, top = value.getTextSize() + 8 * d;
        int max = 1;
        for (int v : data) max = Math.max(max, v);
        canvas.drawLine(0, top, w, top, grid);
        canvas.drawLine(0, (top + bottom) / 2, w, (top + bottom) / 2, grid);
        float slot = w / 7f, barW = Math.min(slot * 0.5f, 28 * d), radius = 8 * d;
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -6);
        SimpleDateFormat f = new SimpleDateFormat("EEE", Locale.ENGLISH);
        for (int i = 0; i < 7; i++) {
            float cx = slot * i + slot / 2f;
            float bh = Math.max(data[i] > 0 ? 6 * d : 3 * d, (bottom - top) * data[i] / max);
            r.set(cx - barW / 2, bottom - bh, cx + barW / 2, bottom);
            canvas.drawRoundRect(r, radius, radius, i == 6 ? bar : barSoft);
            if (data[i] > 0) canvas.drawText(String.valueOf(data[i]), cx, r.top - 6 * d, value);
            canvas.drawText(i == 6 ? "Today" : f.format(c.getTime()), cx, h - 2 * d, i == 6 ? labelToday : label);
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
    }
}
