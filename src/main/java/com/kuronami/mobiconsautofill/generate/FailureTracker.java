package com.kuronami.mobiconsautofill.generate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Negative cache for radar icon generation, keyed by entity type and variant.
 *
 * A key that fails is retried at most twice, one cooldown apart, and is then
 * skipped until {@link #clear()} (world change or resource reload). A key that
 * throws is isolated after two exceptions. The cooldown is counted in frames,
 * advanced by {@link #tick()}.
 */
public final class FailureTracker {
    public static final int MAX_ATTEMPTS = 3;
    public static final int MAX_EXCEPTION_ATTEMPTS = 2;
    public static final long COOLDOWN_FRAMES = 60;

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private long frame;

    public void tick() {
        frame++;
    }

    public boolean shouldAttempt(String key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            return true;
        }
        if (entry.isolated()) {
            return false;
        }
        return frame - entry.lastFrame >= COOLDOWN_FRAMES;
    }

    public boolean isIsolated(String key) {
        Entry entry = entries.get(key);
        return entry != null && entry.isolated();
    }

    public void recordFailure(String key, String reason) {
        entries.computeIfAbsent(key, ignored -> new Entry()).fail(frame, reason, false);
    }

    public void recordException(String key, String reason) {
        entries.computeIfAbsent(key, ignored -> new Entry()).fail(frame, reason, true);
    }

    public void recordSuccess(String key) {
        entries.remove(key);
    }

    /** Up to {@code limit} failing or isolated keys with their reason, for /mobiconfill stats. */
    public List<String> recentFailures(int limit) {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Entry> entry : entries.entrySet()) {
            if (lines.size() >= limit) {
                break;
            }
            Entry value = entry.getValue();
            lines.add(entry.getKey() + " [" + value.reason + " x" + value.attempts
                    + (value.isolated() ? ", isolated" : "") + "]");
        }
        return lines;
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
        frame = 0;
    }

    private static final class Entry {
        private int attempts;
        private int exceptionAttempts;
        private long lastFrame;
        private String reason = "unknown";

        private void fail(long frame, String reason, boolean exception) {
            attempts++;
            if (exception) {
                exceptionAttempts++;
            }
            lastFrame = frame;
            if (reason != null && !reason.isBlank()) {
                this.reason = reason;
            }
        }

        private boolean isolated() {
            return attempts >= MAX_ATTEMPTS || exceptionAttempts >= MAX_EXCEPTION_ATTEMPTS;
        }
    }
}
