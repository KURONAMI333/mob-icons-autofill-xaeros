package com.kuronami.mobiconsautofill.generate;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Bounded FIFO of work that did not fit in the frame budget. */
public final class PendingQueue<K, V> {
    private final int capacity;
    private final LinkedHashMap<K, V> entries = new LinkedHashMap<>();

    public PendingQueue(int capacity) {
        this.capacity = capacity;
    }

    /** Adds or refreshes an entry. Returns false when a new entry would exceed the capacity. */
    public boolean offer(K key, V value) {
        if (!entries.containsKey(key) && entries.size() >= capacity) {
            return false;
        }
        entries.put(key, value);
        return true;
    }

    public Map.Entry<K, V> poll() {
        Iterator<Map.Entry<K, V>> iterator = entries.entrySet().iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        Map.Entry<K, V> next = iterator.next();
        iterator.remove();
        return next;
    }

    public int size() {
        return entries.size();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public void clear() {
        entries.clear();
    }
}
