package com.kuronami.mobiconsautofill.generate;

import java.util.List;

/**
 * The decision core of radar icon autofill: the per-key negative cache plus
 * the global circuit breaker. Kept free of Minecraft types so retry limits,
 * atlas-full short-circuiting and key isolation are covered by JUnit tests.
 */
public final class FillGuard {
    public static final int BREAKER_THRESHOLD = 5;

    private final FailureTracker failures = new FailureTracker();
    private final CircuitBreaker breaker = new CircuitBreaker(BREAKER_THRESHOLD);

    public void tick() {
        failures.tick();
    }

    public boolean canAttempt(String key, boolean atlasFull) {
        return !atlasFull && !breaker.isOpen() && failures.shouldAttempt(key);
    }

    public boolean isOpen() {
        return breaker.isOpen();
    }

    public boolean isIsolated(String key) {
        return failures.isIsolated(key);
    }

    public void recordFailure(String key, String reason) {
        failures.recordFailure(key, reason);
    }

    public void recordException(String key, String reason) {
        failures.recordException(key, reason);
        breaker.recordFailure(key);
    }

    public void recordSuccess(String key) {
        failures.recordSuccess(key);
        breaker.recordSuccess();
    }

    public List<String> recentFailures(int limit) {
        return failures.recentFailures(limit);
    }

    public int failureCount() {
        return failures.size();
    }

    public void clear() {
        failures.clear();
        breaker.reset();
    }
}
