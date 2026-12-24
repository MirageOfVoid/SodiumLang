package net.sodm.util;

import java.time.Duration;

public class Timer {
    private long startTime;
    private long stopTime;
    private boolean isRunning;

    public void start() {
        startTime = System.nanoTime();
        isRunning = true;
    }

    public void stop() {
        if (isRunning) {
            stopTime = System.nanoTime();
            isRunning = false;
        }
    }

    public Duration getTime() {
        long endTime = isRunning ? System.nanoTime() : stopTime;
        return Duration.ofNanos(endTime - startTime);
    }
}
