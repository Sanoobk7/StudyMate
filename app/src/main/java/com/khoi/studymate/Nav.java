package com.khoi.studymate;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.widget.ImageView;
import android.widget.TextView;

/** Bottom navigation shared by the three main screens. Tabs are reordered, not recreated, so a running timer keeps going. */
final class Nav {
    static final int TASKS = 0, FOCUS = 1, PROGRESS = 2;

    private static final int[] ITEMS = {R.id.navTasks, R.id.navFocus, R.id.navProgress};
    private static final int[] PILLS = {R.id.navTasksPill, R.id.navFocusPill, R.id.navProgressPill};
    private static final int[] ICONS = {R.id.navTasksIcon, R.id.navFocusIcon, R.id.navProgressIcon};
    private static final int[] LABELS = {R.id.navTasksLabel, R.id.navFocusLabel, R.id.navProgressLabel};
    private static final Class<?>[] TARGETS = {MainActivity.class, FocusActivity.class, ProgressActivity.class};

    private Nav() {}

    static void bind(Activity a, int selected) {
        int on = a.getColor(R.color.primary), off = a.getColor(R.color.muted);
        for (int i = 0; i < ITEMS.length; i++) {
            boolean sel = i == selected;
            a.findViewById(PILLS[i]).setBackgroundResource(sel ? R.drawable.nav_pill : 0);
            ((ImageView) a.findViewById(ICONS[i])).setImageTintList(ColorStateList.valueOf(sel ? on : off));
            TextView label = a.findViewById(LABELS[i]);
            label.setTextColor(sel ? on : off);
            final int target = i;
            a.findViewById(ITEMS[i]).setOnClickListener(v -> {
                if (target == selected) return;
                a.startActivity(new Intent(a, TARGETS[target]).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                a.overridePendingTransition(0, 0);
            });
        }
    }
}
