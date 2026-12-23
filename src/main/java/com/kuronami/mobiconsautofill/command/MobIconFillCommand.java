package com.kuronami.mobiconsautofill.command;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.kuronami.mobiconsautofill.generate.RgbaImage;
import com.kuronami.mobiconsautofill.xaero.IconFillService;
import com.kuronami.mobiconsautofill.xaero.RenderedIcon;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Debug commands:
 *
 * /mobiconfill stats   counters for the hook
 * /mobiconfill dump    contact sheet of every cached icon (64px and 20px side by side)
 * /mobiconfill test30  force-captures nearby mobs, writes a contact sheet and a JSON report
 */
public final class MobIconFillCommand {
    private static final int MAX_BENCH = 30;

    private MobIconFillCommand() {
    }

    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mobiconfill")
                .then(Commands.literal("stats").executes(context -> {
                    success(context, IconFillService.getInstance().statsLine());
                    return 1;
                }))
                .then(Commands.literal("dump").executes(context -> {
                    success(context, dump());
                    return 1;
                }))
                .then(Commands.literal("test30")
                        .executes(context -> test30(context, 48))
                        .then(Commands.argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(4, 128))
                                .executes(context -> test30(context,
                                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "radius"))))));
    }

    private static void success(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendSuccess(() -> Component.literal(message).withStyle(ChatFormatting.GRAY), false);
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

    private static int test30(CommandContext<CommandSourceStack> context, int radius) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return 0;
        }
        List<LivingEntity> nearby = minecraft.level.getEntitiesOfClass(LivingEntity.class,
                minecraft.player.getBoundingBox().inflate(radius), entity -> !(entity instanceof Player));
        Map<String, LivingEntity> unique = new LinkedHashMap<>();
        for (LivingEntity entity : nearby) {
            unique.putIfAbsent(EntityType.getKey(entity.getType()).toString(), entity);
        }
        List<LivingEntity> bench = new ArrayList<>(unique.values());
        if (bench.size() > MAX_BENCH) {
            bench = bench.subList(0, MAX_BENCH);
        }
        if (bench.isEmpty()) {
            success(context, "mobiconfill: no mobs within " + radius + " blocks");
            return 0;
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
                if (result.mode() == com.kuronami.mobiconsautofill.generate.RegionMode.HEAD) {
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
            success(context, "mobiconfill: test30 export failed: " + failure);
            return 0;
        }
        String summary = String.format(Locale.ROOT,
                "mobiconfill: test30 captured %d/%d (HEAD %d, FULL %d, errors %d) -> %s / %s",
                images.size(), bench.size(), heads, images.size() - heads, errors, montagePath, jsonPath);
        success(context, summary);
        return images.size();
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
