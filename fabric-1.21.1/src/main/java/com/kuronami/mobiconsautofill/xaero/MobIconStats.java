package com.kuronami.mobiconsautofill.xaero;

import java.util.Locale;

/** Counters for /mobiconfill stats and the debug log. */
public final class MobIconStats {
    public long interventions;
    public long generated;
    public long skippedExisting;
    public long skippedTransient;
    public long failures;
    public long exceptions;

    public String summary(int cacheSize, int pendingSize, boolean breakerOpen) {
        return String.format(Locale.ROOT,
                "interventions=%d generated=%d skippedExisting=%d skippedTransient=%d failures=%d "
                        + "exceptions=%d cache=%d pending=%d breaker=%s",
                interventions, generated, skippedExisting, skippedTransient, failures,
                exceptions, cacheSize, pendingSize, breakerOpen ? "open" : "closed");
    }

    public void reset() {
        interventions = 0;
        generated = 0;
        skippedExisting = 0;
        skippedTransient = 0;
        failures = 0;
        exceptions = 0;
    }
}
