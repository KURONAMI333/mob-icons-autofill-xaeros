package com.kuronami.mobiconsautofill.command;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.kuronami.mobiconsautofill.generate.RegionMode;
import com.kuronami.mobiconsautofill.generate.RgbaImage;
import com.kuronami.mobiconsautofill.xaero.IconFillService;
import com.kuronami.mobiconsautofill.xaero.RenderedIcon;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Debug commands, read from chat before the server gets them:
 *
 * /mobiconfill stats   counters for the hook
 * /mobiconfill dump    contact sheet of every cached icon (64px and 20px side by side)
 * /mobiconfill test30  force-captures nearby mobs, writes a contact sheet and a JSON report
 */
public final class MobIconFillCommand {
    private static final int MAX_BENCH = 30;

    private MobIconFillCommand() {
    }

    /** Returns true when the command belonged to this mod and must not be sent to the server. */
    public static boolean handle(String rawCommand) {
        if (rawCommand == null) {
            return false;
        }
        String command = rawCommand.startsWith("/") ? rawCommand.substring(1) : rawCommand;
        String[] parts = command.trim().split("\\s+");
        if (parts.length == 0 || !"mobiconfill".equals(parts[0])) {
            return false;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        String sub = parts.length > 1 ? parts[1] : "stats";
        switch (sub) {
            case "stats" -> reply(player, IconFillService.getInstance().statsLine());
            case "dump" -> reply(player, dump());
            case "test30" -> {
                int radius = 48;
                if (parts.length > 2) {
                    try {
                        radius = Math.max(4, Math.min(128, Integer.parseInt(parts[2])));
                    } catch (NumberFormatException ignored) {
                    }
                }
                test30(player, radius);
            }
            default -> reply(player, "mobiconfill: unknown subcommand " + sub);
        }
        return true;
    }

    private static void reply(LocalPlayer player, String message) {
        player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.GRAY), false);
    }

    private static String dump() {
        IconFillService service = IconFillService.getInstance();
        List<RenderedIcon> icons = service.cachedIcons();
        if (icons.isEmpty()) {
            return "mobiconfill: no cached icons yet";
        }
        List<RgbaImage> images = new ArrayList<>();
        for (RenderedIcon icon : icons) {
            images.add(new RgbaImage(64, 64, icon.pixels().clone()));
        }
        RgbaImage sheet = ContactSheet.build(images, 64, 20, 6, 4);
        Path path = Minecraft.getInstance().gameDirectory.toPath().resolve("mobiconfill_montage.png");
        try {
            DebugExports.writePng(sheet, path);
            return "mobiconfill: wrote " + icons.size() + " icons to " + path;
        } catch (Throwable failure) {
            return "mobiconfill: dump failed: " + failure;
        }
    }

    private static void test30(LocalPlayer player, int radius) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        List<LivingEntity> nearby = minecraft.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius), entity -> !(entity instanceof Player));
        Map<String, LivingEntity> unique = new LinkedHashMap<>();
        for (LivingEntity entity : nearby) {
            unique.putIfAbsent(EntityType.getKey(entity.getType()).toString(), entity);
        }
        List<LivingEntity> bench = new ArrayList<>(unique.values());
        if (bench.size() > MAX_BENCH) {
            bench = bench.subList(0, MAX_BENCH);
        }
        if (bench.isEmpty()) {
            reply(player, "mobiconfill: no mobs within " + radius + " blocks");
            return;
        }

        IconFillService service = IconFillService.getInstance();
        List<IconFillService.BenchResult> results = new ArrayList<>();
        List<RgbaImage> images = new ArrayList<>();
        int errors = 0;
        int heads = 0;
        for (LivingEntity entity : bench) {
            IconFillService.BenchResult result = service.benchCapture(entity);
            results.add(result);
            if (result.error() != null) {
                errors++;
            } else {
                images.add(result.image());
                if (result.mode() == RegionMode.HEAD) {
                    heads++;
                }
            }
        }

        Path directory = Minecraft.getInstance().gameDirectory.toPath();
        Path montagePath = directory.resolve("mobiconfill_test30_montage.png");
        Path jsonPath = directory.resolve("mobiconfill_test30.json");
        try {
            if (!images.isEmpty()) {
                DebugExports.writePng(ContactSheet.build(images, 64, 20, 6, 4), montagePath);
            }
            Files.writeString(jsonPath, report(radius, results).toString(), StandardCharsets.UTF_8);
        } catch (Throwable failure) {
            reply(player, "mobiconfill: test30 export failed: " + failure);
            return;
        }
        String summary = String.format(Locale.ROOT,
                "mobiconfill: test30 captured %d/%d (HEAD %d, FULL %d, errors %d) -> %s / %s",
                images.size(), bench.size(), heads, images.size() - heads, errors, montagePath, jsonPath);
        reply(player, summary);
    }

    private static JsonObject report(int radius, List<IconFillService.BenchResult> results) {
        JsonObject root = new JsonObject();
        root.addProperty("radius", radius);
        root.addProperty("count", results.size());
        JsonArray entries = new JsonArray();
        for (int i = 0; i < results.size(); i++) {
            IconFillService.BenchResult result = results.get(i);
            JsonObject entry = new JsonObject();
            entry.addProperty("index", i);
            entry.addProperty("entity", result.label());
            entry.addProperty("vertices", result.vertexCount());
            entry.addProperty("mode", result.mode() == null ? "NONE" : result.mode().name());
            entry.addProperty("millis", Math.round(result.millis() * 100.0) / 100.0);
            entry.addProperty("opaqueRatio", Math.round(result.opaqueRatio() * 1000.0) / 1000.0);
            if (result.error() != null) {
                entry.addProperty("error", result.error());
            }
            entries.add(entry);
        }
        root.add("entities", entries);
        return root;
    }
}
