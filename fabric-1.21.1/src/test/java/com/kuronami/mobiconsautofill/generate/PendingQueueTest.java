package com.kuronami.mobiconsautofill.generate;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PendingQueueTest {
    @Test
    void isBoundedAndKeepsInsertionOrder() {
        PendingQueue<String, String> queue = new PendingQueue<>(2);
        assertTrue(queue.offer("a", "A"));
        assertTrue(queue.offer("b", "B"));
        assertFalse(queue.offer("c", "C"));
        assertTrue(queue.offer("a", "A2"), "refreshing an existing key is always allowed");
        assertEquals(2, queue.size());

        Map.Entry<String, String> first = queue.poll();
        assertNotNull(first);
        assertEquals("a", first.getKey());
        assertEquals("A2", first.getValue());
        assertEquals("b", queue.poll().getKey());
        assertNull(queue.poll());
        assertTrue(queue.isEmpty());
    }

    @Test
    void clearEmptiesTheQueue() {
        PendingQueue<String, String> queue = new PendingQueue<>(4);
        queue.offer("a", "A");
        queue.clear();
        assertTrue(queue.isEmpty());
    }
}
