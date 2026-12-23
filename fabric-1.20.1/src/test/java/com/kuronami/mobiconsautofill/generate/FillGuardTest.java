package com.kuronami.mobiconsautofill.generate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression tests for the retry, atlas-full and isolation behavior that used
 * to be untested: a failing key must stop after the attempt limit even when it
 * is drawn every frame, a full atlas must skip before any generation, and one
 * broken mob must not stop the others.
 */
class FillGuardTest {
    private static final String FAILING = "minecraft:cow|cow";
    private static final String BROKEN = "minecraft:broken|";
    private static final String HEALTHY = "minecraft:healthy|";

    @Test
    void failingKeyStopsAfterAttemptLimit() {
        FillGuard guard = new FillGuard();
        int attempts = 0;
        for (int frame = 0; frame < 1000; frame++) {
            guard.tick();
            if (guard.canAttempt(FAILING, false)) {
                attempts++;
                guard.recordFailure(FAILING, "no geometry");
            }
        }
        assertEquals(FailureTracker.MAX_ATTEMPTS, attempts);
        assertTrue(guard.isIsolated(FAILING));
    }

    @Test
    void retriesAreSpacedByTheCooldown() {
        FillGuard guard = new FillGuard();
        int attempts = 0;
        for (int frame = 0; frame < 130; frame++) {
            guard.tick();
            if (guard.canAttempt(FAILING, false)) {
                attempts++;
                guard.recordFailure(FAILING, "no geometry");
            }
        }
        assertEquals(3, attempts);
    }

    @Test
    void fullAtlasSkipsBeforeAnyGeneration() {
        FillGuard guard = new FillGuard();
        int attempts = 0;
        for (int frame = 0; frame < 100; frame++) {
            guard.tick();
            if (guard.canAttempt(FAILING, true)) {
                attempts++;
            }
        }
        assertEquals(0, attempts);
    }

    @Test
    void brokenMobDoesNotStopTheOthers() {
        FillGuard guard = new FillGuard();
        int brokenAttempts = 0;
        int healthyGenerated = 0;
        for (int frame = 0; frame < 200; frame++) {
            guard.tick();
            if (guard.canAttempt(BROKEN, false)) {
                brokenAttempts++;
                guard.recordException(BROKEN, "IllegalStateException");
            }
            if (guard.canAttempt(HEALTHY, false)) {
                healthyGenerated++;
                guard.recordSuccess(HEALTHY);
            }
        }
        assertFalse(guard.isOpen());
        assertEquals(FailureTracker.MAX_EXCEPTION_ATTEMPTS, brokenAttempts);
        assertTrue(guard.isIsolated(BROKEN));
        assertTrue(healthyGenerated > 100, "healthy mob kept generating: " + healthyGenerated);
    }

    @Test
    void clearForgetsFailures() {
        FillGuard guard = new FillGuard();
        guard.recordFailure(FAILING, "no geometry");
        guard.recordFailure(FAILING, "no geometry");
        guard.recordFailure(FAILING, "no geometry");
        assertTrue(guard.isIsolated(FAILING));
        guard.clear();
        assertFalse(guard.isIsolated(FAILING));
        assertTrue(guard.canAttempt(FAILING, false));
    }
}
