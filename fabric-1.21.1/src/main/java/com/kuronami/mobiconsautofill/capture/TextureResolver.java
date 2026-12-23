package com.kuronami.mobiconsautofill.capture;

import com.kuronami.mobiconsautofill.util.Reflect;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * RenderType to texture lookup without depending on field names. Iris wraps
 * render types in its own layer classes, so the wrapper chain is unwrapped by
 * value type before the texture shard is located by declared type. The shard is
 * widened to public by the cell's access widener.
 */
public final class TextureResolver {
    private static final int MAX_CACHE = 512;

    private final Map<RenderType, String> cache = new IdentityHashMap<>();

    public String resolve(RenderType renderType) {
        if (cache.containsKey(renderType)) {
            return cache.get(renderType);
        }
        String texture = compute(renderType);
        if (cache.size() < MAX_CACHE) {
            cache.put(renderType, texture);
        }
        return texture;
    }

    private static String compute(RenderType renderType) {
        try {
            String direct = findTexture(renderType);
            if (direct != null) {
                return direct;
            }
            Object unwrapped = Reflect.unwrapFirst(renderType, RenderType.class, 2);
            if (unwrapped != null && unwrapped != renderType) {
                return findTexture(unwrapped);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String findTexture(Object root) {
        Object shard = Reflect.unwrapFirst(root, TextureStateShard.class, 3);
        if (shard == null) {
            return null;
        }
        Object optional = Reflect.unwrapFirst(shard, Optional.class, 1);
        if (optional instanceof Optional<?> value && value.isPresent()
                && value.get() instanceof ResourceLocation location) {
            return isExcluded(location.getPath()) ? null : location.toString();
        }
        return null;
    }

    static boolean isExcluded(String path) {
        return path.startsWith("textures/atlas/")
                || path.startsWith("textures/font/")
                || path.startsWith("textures/gui/")
                || path.startsWith("textures/misc/")
                || path.contains("/particle/")
                || path.contains("shadow");
    }
}
