package com.kuronami.mobiconsautofill.generate;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Samples entity textures through the resource manager, with a small LRU. */
public final class ResourceTextureSource implements TextureSampler {
    private static final int MAX_TEXTURES = 32;
    private static final int MISSING_COLOR = 0xFF808080;

    private final Map<String, Pixels> cache = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Pixels> eldest) {
            return size() > MAX_TEXTURES;
        }
    };

    @Override
    public int sample(String texture, float u, float v) {
        Pixels pixels = pixels(texture);
        if (pixels == null) {
            return MISSING_COLOR;
        }
        int x = Math.min(pixels.width - 1, Math.max(0, (int) (u * pixels.width)));
        int y = Math.min(pixels.height - 1, Math.max(0, (int) (v * pixels.height)));
        return pixels.argb[y * pixels.width + x];
    }

    public void clear() {
        cache.clear();
    }

    private Pixels pixels(String texture) {
        Pixels cached = cache.get(texture);
        if (cached != null) {
            return cached;
        }
        Pixels loaded = load(texture);
        if (loaded != null) {
            cache.put(texture, loaded);
        }
        return loaded;
    }

    private static Pixels load(String texture) {
        try {
            ResourceLocation location = ResourceLocation.tryParse(texture);
            if (location == null) {
                return null;
            }
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(location);
            if (resource.isEmpty()) {
                return null;
            }
            try (NativeImage image = NativeImage.read(resource.get().open())) {
                int width = image.getWidth();
                int height = image.getHeight();
                int[] argb = new int[width * height];
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        argb[y * width + x] = toArgb(image.getPixelRGBA(x, y));
                    }
                }
                return new Pixels(width, height, argb);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int toArgb(int abgr) {
        int alpha = abgr >>> 24;
        int red = abgr & 0xFF;
        int green = (abgr >>> 8) & 0xFF;
        int blue = (abgr >>> 16) & 0xFF;
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private record Pixels(int width, int height, int[] argb) {
    }
}
