package com.khoi.studymate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Circular progress ring used by the focus timer. */
public class RingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private float progress = 0f;

    public RingView(Context c, AttributeSet a) {
        super(c, a);
        float w = 18 * getResources().getDisplayMetrics().density;
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(w);
        track.setColor(Color.parseColor("#DEEAF6"));
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(w);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setColor(Color.parseColor("#F0882B"));
    }

    public void setProgress(float p) {
        progress = Math.max(0f, Math.min(1f, p));
        invalidate();
    }

    public void setColor(int color) {
        arc.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight()) - track.getStrokeWidth();
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        box.set(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2);
        canvas.drawArc(box, 0, 360, false, track);
        canvas.drawArc(box, -90, 360 * progress, false, arc);
    }
}
