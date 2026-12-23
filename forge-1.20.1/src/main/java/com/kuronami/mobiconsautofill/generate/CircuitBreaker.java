package com.kuronami.mobiconsautofill.generate;

/** Stops autofill for the session after too many consecutive generation failures. */
public final class CircuitBreaker {
    private final int threshold;
    private int consecutiveFailures;
    private boolean open;

    public CircuitBreaker(int threshold) {
        this.threshold = Math.max(1, threshold);
    }

    public void recordSuccess() {
        if (!open) {
            consecutiveFailures = 0;
        }
    }

    public void recordFailure() {
        if (open) {
            return;
        }
        consecutiveFailures++;
        if (consecutiveFailures >= threshold) {
            open = true;
        }
    }

    public boolean isOpen() {
        return open;
    }

    public int consecutiveFailures() {
        return consecutiveFailures;
    }

    public void reset() {
        open = false;
        consecutiveFailures = 0;
    }
}
