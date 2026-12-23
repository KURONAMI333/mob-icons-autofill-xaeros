package com.kuronami.mobiconsautofill.generate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CircuitBreakerTest {
    @Test
    void opensAfterFiveDifferentKeys() {
        CircuitBreaker breaker = new CircuitBreaker(5);
        for (int i = 0; i < 4; i++) {
            breaker.recordFailure("mob" + i);
        }
        assertFalse(breaker.isOpen());
        breaker.recordFailure("mob4");
        assertTrue(breaker.isOpen());
        assertEquals(5, breaker.distinctFailures());
    }

    @Test
    void oneKeyRepeatedNeverOpens() {
        CircuitBreaker breaker = new CircuitBreaker(5);
        for (int i = 0; i < 100; i++) {
            breaker.recordFailure("minecraft:broken");
        }
        assertFalse(breaker.isOpen());
        assertEquals(1, breaker.distinctFailures());
    }

    @Test
    void successBreaksTheStreak() {
        CircuitBreaker breaker = new CircuitBreaker(5);
        for (int i = 0; i < 4; i++) {
            breaker.recordFailure("mob" + i);
        }
        breaker.recordSuccess();
        for (int i = 0; i < 4; i++) {
            breaker.recordFailure("mob" + i);
        }
        assertFalse(breaker.isOpen());
    }

    @Test
    void staysOpenUntilReset() {
        CircuitBreaker breaker = new CircuitBreaker(2);
        breaker.recordFailure("mob0");
        breaker.recordFailure("mob1");
        assertTrue(breaker.isOpen());
        breaker.recordSuccess();
        assertTrue(breaker.isOpen());
        breaker.reset();
        assertFalse(breaker.isOpen());
    }
}
