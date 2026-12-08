package com.khoi.studymate;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Circular progress ring with rounded ends and a smooth animation between values. */
public class RingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private float progress = 0f, shown = 0f;
    private ValueAnimator anim;

    public RingView(Context c, AttributeSet a) {
        super(c, a);
        track.setStyle(Paint.Style.STROKE);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.ROUND);
        track.setColor(c.getColor(R.color.surface2));
        arc.setColor(c.getColor(R.color.primary));
        setStrokeDp(14);
    }

    public void setStrokeDp(float dp) {
        float w = dp * getResources().getDisplayMetrics().density;
        track.setStrokeWidth(w);
        arc.setStrokeWidth(w);
        invalidate();
    }

    public void setColors(int trackColor, int arcColor) {
        track.setColor(trackColor);
        arc.setColor(arcColor);
        invalidate();
    }

    public void setColor(int arcColor) {
        arc.setColor(arcColor);
        invalidate();
    }

    /** Animated update, used for summary values. */
    public void setProgress(float p) {
        progress = Math.max(0f, Math.min(1f, p));
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(shown, progress);
        anim.setDuration(600);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(va -> {
            shown = (float) va.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    /** Immediate update, used by the ticking timer. */
    public void setProgressNow(float p) {
        if (anim != null) anim.cancel();
        progress = shown = Math.max(0f, Math.min(1f, p));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight()) - track.getStrokeWidth();
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        box.set(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2);
        canvas.drawArc(box, 0, 360, false, track);
        if (shown > 0.001f) canvas.drawArc(box, -90, 360 * shown, false, arc);
    }
}
