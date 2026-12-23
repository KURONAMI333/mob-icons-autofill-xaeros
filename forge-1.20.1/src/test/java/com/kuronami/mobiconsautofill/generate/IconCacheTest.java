package com.kuronami.mobiconsautofill.generate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IconCacheTest {
    @Test
    void evictsLeastRecentlyUsed() {
        IconCache<String, String> cache = new IconCache<>(2);
        cache.put("a", "A");
        cache.put("b", "B");
        assertEquals("A", cache.get("a"));
        cache.put("c", "C");
        assertEquals(2, cache.size());
        assertEquals("A", cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals("C", cache.get("c"));
    }

    @Test
    void clearRemovesEverything() {
        IconCache<String, String> cache = new IconCache<>(4);
        cache.put("a", "A");
        cache.clear();
        assertEquals(0, cache.size());
    }
}
