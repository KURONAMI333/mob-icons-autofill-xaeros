package com.kuronami.mobiconsautofill.generate;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Stops autofill for the session when too many different keys fail in a row.
 *
 * The count is of distinct keys, not of failures: one broken mob that throws
 * on every frame only counts once, so it cannot stop the others. A success
 * clears the streak. A single key is isolated by {@link FailureTracker}, not
 * here.
 */
public final class CircuitBreaker {
    private final int threshold;
    private final Set<String> consecutiveFailureKeys = new LinkedHashSet<>();
    private boolean open;

    public CircuitBreaker(int threshold) {
        this.threshold = Math.max(1, threshold);
    }

    public void recordSuccess() {
        if (!open) {
            consecutiveFailureKeys.clear();
        }
    }

    public void recordFailure(String key) {
        if (open) {
            return;
        }
        consecutiveFailureKeys.add(key == null ? "unknown" : key);
        if (consecutiveFailureKeys.size() >= threshold) {
            open = true;
        }
    }

    public boolean isOpen() {
        return open;
    }

    public int distinctFailures() {
        return consecutiveFailureKeys.size();
    }

    public void reset() {
        open = false;
        consecutiveFailureKeys.clear();
    }
}
