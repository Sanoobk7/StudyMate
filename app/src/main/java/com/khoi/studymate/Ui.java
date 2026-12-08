package com.khoi.studymate;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.TextView;

/** Small UI helpers shared by all screens: edge-to-edge insets, chips and subject colours. */
final class Ui {
    private Ui() {}

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static boolean isNight(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Draws the app behind the status and navigation bars (required on Android 15) and pads the content so
     * nothing is hidden: the top of {@code root} gets the status-bar height, the bottom navigation (or the root
     * when there is none) gets the navigation-bar / keyboard height, and a floating button is lifted with it.
     */
    static void edgeToEdge(Activity a, View root) {
        Window w = a.getWindow();
        boolean night = isNight(a);
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController ctl = w.getInsetsController();
            if (ctl != null) {
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                ctl.setSystemBarsAppearance(night ? 0 : light, light);
            }
        } else {
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!night) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            w.getDecorView().setSystemUiVisibility(flags);
        }
        if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(false);

        final View nav = root.findViewById(R.id.navBar);
        final View fab = root.findViewById(R.id.fab);
        final int top0 = root.getPaddingTop(), bottom0 = root.getPaddingBottom();
        final int navBottom0 = nav != null ? nav.getPaddingBottom() : 0;
        final int fabMargin0 = fab != null ? ((ViewGroup.MarginLayoutParams) fab.getLayoutParams()).bottomMargin : 0;

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top, bottom, left, right;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                Insets ime = insets.getInsets(WindowInsets.Type.ime());
                top = bars.top;
                left = bars.left;
                right = bars.right;
                bottom = Math.max(bars.bottom, ime.bottom);
            } else {
                top = insets.getSystemWindowInsetTop();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            if (nav != null) {
                v.setPadding(left, top0 + top, right, bottom0);
                nav.setPadding(nav.getPaddingLeft(), nav.getPaddingTop(), nav.getPaddingRight(), navBottom0 + bottom);
                if (fab != null) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) fab.getLayoutParams();
                    lp.bottomMargin = fabMargin0 + bottom;
                    fab.setLayoutParams(lp);
                }
            } else {
                v.setPadding(left, top0 + top, right, bottom0 + bottom);
            }
            return insets;
        });
        root.requestApplyInsets();
    }

    static void setChip(TextView chip, boolean on) {
        chip.setBackgroundResource(on ? R.drawable.chip_on : R.drawable.chip_off);
        chip.setTextColor(chip.getContext().getColor(on ? R.color.primary : R.color.ink));
        chip.setSelected(on);
    }

    static void setSegment(TextView seg, boolean on) {
        seg.setBackgroundResource(on ? R.drawable.segment_on : 0);
        seg.setElevation(on ? dp(seg.getContext(), 1) : 0);
        seg.setTextColor(seg.getContext().getColor(on ? R.color.ink : R.color.muted));
    }

    static final String[] SUBJECTS = {"Maths", "Literature", "English", "Physics", "Chemistry", "Biology", "History", "IT", "Other"};
    private static final int[] SUBJECT_COLORS = {
            0xFF6366F1, 0xFFEC4899, 0xFF0EA5E9, 0xFFF59E0B, 0xFF10B981, 0xFF22C55E, 0xFFA855F7, 0xFF3B82F6, 0xFF64748B};

    static int subjectColor(String subject) {
        if (subject == null || subject.isEmpty()) return SUBJECT_COLORS[SUBJECT_COLORS.length - 1];
        for (int i = 0; i < SUBJECTS.length; i++) if (SUBJECTS[i].equalsIgnoreCase(subject)) return SUBJECT_COLORS[i];
        return SUBJECT_COLORS[Math.abs(subject.toLowerCase().hashCode()) % (SUBJECT_COLORS.length - 1)];
    }

    /** Rounded, tinted background for subject pills: the subject colour at low opacity. */
    static GradientDrawable softPill(Context c, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(c, 10));
        d.setColor(Color.argb(isNight(c) ? 60 : 30, Color.red(color), Color.green(color), Color.blue(color)));
        return d;
    }

    static GradientDrawable roundRect(Context c, int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(c, radiusDp));
        d.setColor(color);
        return d;
    }
}
