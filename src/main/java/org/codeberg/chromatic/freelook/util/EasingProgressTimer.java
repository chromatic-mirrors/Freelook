package org.codeberg.chromatic.freelook.util;

public class EasingProgressTimer {

    private static final long DURATION_MS = 650L;
    private static final double EASING_STRENGTH = 10.0;

    private long startTime;
    private boolean active = false;

    public void start() {
        startTime = System.currentTimeMillis();
        active = true;
    }

    public void stop() {
        active = false;
    }

    public boolean isComplete() {
        return active && getElapsed() >= DURATION_MS;
    }

    public float getProgress() {
        if (!active) return 0f;

        long elapsed = getElapsed();
        if (elapsed >= DURATION_MS) return 1f;

        return (float) (1.0 - Math.pow(2.0, -EASING_STRENGTH * elapsed / DURATION_MS));
    }

    private long getElapsed() {
        return System.currentTimeMillis() - startTime;
    }
}
