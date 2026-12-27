package com.jeremykenedy.canopydrift;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.FrameLayout;

public final class CanopySceneView extends FrameLayout {
    private final ForestRenderer renderer;
    private final View clock;
    private boolean running;
    private final Runnable tick =
            new Runnable() {
                @Override
                public void run() {
                    if (running && clock != null) {
                        clock.invalidate();
                        postDelayed(this, 1000);
                    }
                }
            };

    public CanopySceneView(Context context) {
        super(context);
        renderer =
                new ForestRenderer(
                        context,
                        new SceneSettings(PreferenceManager.getDefaultSharedPreferences(context)));
        addView(renderer, new FrameLayout.LayoutParams(-1, -1));
        if (PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean("show_clock", false)) {
            clock =
                    new View(context) {
                        private final ClockOverlay overlay = new ClockOverlay(getContext());

                        @Override
                        protected void onDraw(Canvas canvas) {
                            overlay.draw(
                                    canvas,
                                    getWidth(),
                                    getHeight(),
                                    SystemClock.uptimeMillis() / 1000f);
                        }
                    };
            clock.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(clock, new FrameLayout.LayoutParams(-1, -1));
        } else clock = null;
    }

    public void start() {
        running = true;
        renderer.start();
        removeCallbacks(tick);
        post(tick);
    }

    public void stop() {
        running = false;
        removeCallbacks(tick);
        renderer.stop();
    }
}
