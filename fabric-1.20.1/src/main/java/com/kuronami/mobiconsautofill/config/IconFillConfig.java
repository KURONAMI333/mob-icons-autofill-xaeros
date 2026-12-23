package com.kuronami.mobiconsautofill.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client config backed by config/mob_icons_autofill_xaeros.json. Defaults are
 * what most players should run; the file is only an escape hatch and is
 * written once with the defaults when it does not exist yet.
 */
public final class IconFillConfig {
    private static final String FILE_NAME = "mob_icons_autofill_xaeros.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static JsonObject values;

    private IconFillConfig() {
    }

    private static synchronized JsonObject values() {
        if (values == null) {
            load();
        }
        return values;
    }

    public static JsonObject load() {
        JsonObject defaults = new JsonObject();
        defaults.addProperty("enabled", true);
        defaults.addProperty("maxPerFrame", 1);
        defaults.addProperty("maxMsPerFrame", 3);
        defaults.addProperty("maxPerSecond", 20);
        defaults.addProperty("overrideExplicitDot", false);
        defaults.addProperty("debugLog", false);
        try {
            Path path = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(FILE_NAME);
            if (Files.exists(path)) {
                JsonObject parsed = JsonParser.parseString(
                        Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
                for (String key : defaults.keySet()) {
                    if (parsed.has(key)) {
                        defaults.add(key, parsed.get(key));
                    }
                }
            } else {
                Files.createDirectories(path.getParent());
                Files.writeString(path, GSON.toJson(defaults), StandardCharsets.UTF_8);
            }
        } catch (Throwable ignored) {
        }
        values = defaults;
        return defaults;
    }

    public static boolean enabled() {
        return booleanValue("enabled", true);
    }

    public static int maxPerFrame() {
        return intValue("maxPerFrame", 1, 1, 8);
    }

    public static long maxNanosPerFrame() {
        return intValue("maxMsPerFrame", 3, 1, 50) * 1_000_000L;
    }

    public static int maxPerSecond() {
        return intValue("maxPerSecond", 20, 1, 200);
    }

    public static boolean overrideExplicitDot() {
        return booleanValue("overrideExplicitDot", false);
    }

    public static boolean debugLog() {
        return booleanValue("debugLog", false);
    }

    private static boolean booleanValue(String key, boolean fallback) {
        try {
            return values().get(key).getAsBoolean();
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int intValue(String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, values().get(key).getAsInt()));
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
