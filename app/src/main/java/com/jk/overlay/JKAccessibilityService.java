package com.jk.overlay;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class JKAccessibilityService extends AccessibilityService {
    private static JKAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public static JKAccessibilityService getInstance() {
        return instance;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        super.onDestroy();
    }

    public void performSwipe(final float x1, final float y1, final float x2, final float y2, final long durationMs) {
        if (instance == null) return;
        try {
            Path path = new Path();
            path.moveTo(x1, y1);
            path.lineTo(x2, y2);
            long dur = Math.max(20L, durationMs);
            GestureDescription.StrokeDescription stroke =
                    new GestureDescription.StrokeDescription(path, 0, dur);
            GestureDescription gesture = new GestureDescription.Builder().addStroke(stroke).build();
            dispatchGesture(gesture, null, handler);
        } catch (Throwable ignored) {}
    }

    public void performTap(final float x, final float y, final long holdMs) {
        if (instance == null) return;
        try {
            Path path = new Path();
            path.moveTo(x, y);
            path.lineTo(x + 1f, y);
            long dur = Math.max(20L, holdMs);
            GestureDescription.StrokeDescription stroke =
                    new GestureDescription.StrokeDescription(path, 0, dur);
            GestureDescription gesture = new GestureDescription.Builder().addStroke(stroke).build();
            dispatchGesture(gesture, null, handler);
        } catch (Throwable ignored) {}
    }
}
