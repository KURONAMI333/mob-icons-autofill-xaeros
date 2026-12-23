package com.kuronami.mobiconsautofill.generate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerationBudgetTest {
    private long now;

    private GenerationBudget budget(int perFrame, long nanos, int perSecond) {
        return new GenerationBudget(perFrame, nanos, perSecond, () -> now);
    }

    @Test
    void allowsOneGenerationPerFrame() {
        GenerationBudget budget = budget(1, 3_000_000L, 20);
        budget.newFrame();
        assertTrue(budget.tryAcquire());
        assertFalse(budget.tryAcquire());
        budget.newFrame();
        assertTrue(budget.tryAcquire());
    }

    @Test
    void stopsWhenFrameTimeIsSpent() {
        GenerationBudget budget = budget(4, 3_000_000L, 20);
        budget.newFrame();
        assertTrue(budget.tryAcquire());
        budget.recordElapsedNanos(4_000_000L);
        assertFalse(budget.tryAcquire());
        budget.newFrame();
        assertTrue(budget.tryAcquire());
    }

    @Test
    void limitsPerSecondWindow() {
        GenerationBudget budget = budget(1, 3_000_000L, 2);
        for (int i = 0; i < 2; i++) {
            budget.newFrame();
            assertTrue(budget.tryAcquire());
        }
        budget.newFrame();
        assertFalse(budget.tryAcquire(), "third icon inside the same second is refused");
        now = 1_000_000_001L;
        assertTrue(budget.tryAcquire(), "a new second resets the window");
    }

    @Test
    void recordsFrameSpend() {
        GenerationBudget budget = budget(1, 3_000_000L, 20);
        budget.newFrame();
        budget.recordElapsedNanos(1_500_000L);
        assertEquals(1_500_000L, budget.frameSpentNanos());
    }
}
