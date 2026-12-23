package com.kuronami.mobiconsautofill.generate;

import java.util.Map;
import java.util.Collection;

/** Access-ordered LRU map with a fixed capacity. */
public final class IconCache<K, V> {
    private final int capacity;
    private final Map<K, V> entries;

    public IconCache(int capacity) {
        this.capacity = capacity;
        this.entries = new java.util.LinkedHashMap<>(16, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > IconCache.this.capacity;
            }
        };
    }

    public V get(K key) {
        return entries.get(key);
    }

    public V put(K key, V value) {
        entries.put(key, value);
        return value;
    }

    public boolean contains(K key) {
        return entries.containsKey(key);
    }

    public int size() {
        return entries.size();
    }

    public Collection<V> values() {
        return entries.values();
    }

    public void clear() {
        entries.clear();
    }
}
