package com.kuronami.mobiconsautofill.generate;

import java.util.function.LongSupplier;

/** Per-frame and per-second generation limits, driven by an injectable clock. */
public final class GenerationBudget {
    private final int maxPerFrame;
    private final long maxNanosPerFrame;
    private final int maxPerSecond;
    private final LongSupplier clock;
    private long secondWindowStart;
    private int secondCount;
    private int frameCount;
    private long frameSpentNanos;

    public GenerationBudget(int maxPerFrame, long maxNanosPerFrame, int maxPerSecond, LongSupplier clock) {
        this.maxPerFrame = maxPerFrame;
        this.maxNanosPerFrame = maxNanosPerFrame;
        this.maxPerSecond = maxPerSecond;
        this.clock = clock;
        this.secondWindowStart = clock.getAsLong();
    }

    public void newFrame() {
        frameCount = 0;
        frameSpentNanos = 0;
    }

    public boolean tryAcquire() {
        long now = clock.getAsLong();
        if (now - secondWindowStart >= 1_000_000_000L) {
            secondWindowStart = now;
            secondCount = 0;
        }
        if (frameCount >= maxPerFrame || frameSpentNanos >= maxNanosPerFrame || secondCount >= maxPerSecond) {
            return false;
        }
        frameCount++;
        secondCount++;
        return true;
    }

    public void recordElapsedNanos(long nanos) {
        if (nanos > 0) {
            frameSpentNanos += nanos;
        }
    }

    public long frameSpentNanos() {
        return frameSpentNanos;
    }
}
