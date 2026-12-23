package com.kuronami.mobiconsautofill.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client config. Defaults are what most players should run. */
public final class IconFillConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.IntValue MAX_PER_FRAME;
    private static final ForgeConfigSpec.IntValue MAX_MS_PER_FRAME;
    private static final ForgeConfigSpec.IntValue MAX_PER_SECOND;
    private static final ForgeConfigSpec.BooleanValue OVERRIDE_EXPLICIT_DOT;
    private static final ForgeConfigSpec.BooleanValue DEBUG_LOG;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ENABLED = builder.define("enabled", true);
        MAX_PER_FRAME = builder.defineInRange("maxPerFrame", 1, 1, 8);
        MAX_MS_PER_FRAME = builder.defineInRange("maxMsPerFrame", 3, 1, 50);
        MAX_PER_SECOND = builder.defineInRange("maxPerSecond", 20, 1, 200);
        OVERRIDE_EXPLICIT_DOT = builder.define("overrideExplicitDot", false);
        DEBUG_LOG = builder.define("debugLog", false);
        SPEC = builder.build();
    }

    private IconFillConfig() {
    }

    public static boolean enabled() {
        return booleanValue(ENABLED, true);
    }

    public static int maxPerFrame() {
        return intValue(MAX_PER_FRAME, 1);
    }

    public static long maxNanosPerFrame() {
        return intValue(MAX_MS_PER_FRAME, 3) * 1_000_000L;
    }

    public static int maxPerSecond() {
        return intValue(MAX_PER_SECOND, 20);
    }

    public static boolean overrideExplicitDot() {
        return booleanValue(OVERRIDE_EXPLICIT_DOT, false);
    }

    public static boolean debugLog() {
        return booleanValue(DEBUG_LOG, false);
    }

    private static boolean booleanValue(ForgeConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int intValue(ForgeConfigSpec.IntValue value, int fallback) {
        try {
            return value.get();
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
