package com.kuronami.mobiconsautofill.generate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CircuitBreakerTest {
    @Test
    void opensAfterFiveConsecutiveFailures() {
        CircuitBreaker breaker = new CircuitBreaker(5);
        for (int i = 0; i < 4; i++) {
            breaker.recordFailure();
        }
        assertFalse(breaker.isOpen());
        breaker.recordFailure();
        assertTrue(breaker.isOpen());
        assertEquals(5, breaker.consecutiveFailures());
    }

    @Test
    void successBreaksTheStreak() {
        CircuitBreaker breaker = new CircuitBreaker(5);
        for (int i = 0; i < 4; i++) {
            breaker.recordFailure();
        }
        breaker.recordSuccess();
        breaker.recordFailure();
        assertFalse(breaker.isOpen());
    }

    @Test
    void staysOpenUntilReset() {
        CircuitBreaker breaker = new CircuitBreaker(2);
        breaker.recordFailure();
        breaker.recordFailure();
        assertTrue(breaker.isOpen());
        breaker.recordSuccess();
        assertTrue(breaker.isOpen());
        breaker.reset();
        assertFalse(breaker.isOpen());
    }
}
