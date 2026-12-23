package com.kuronami.mobiconsautofill.xaero;

import com.kuronami.mobiconsautofill.MobIconsAutofill;
import com.kuronami.mobiconsautofill.generate.RgbaImage;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import xaero.common.icon.XaeroIcon;
import xaero.common.icon.XaeroIconAtlas;

import java.lang.reflect.Constructor;

/**
 * Owns one plain DynamicTexture (no FBO, no shader, no program) and hands out
 * XaeroIcon slots from it. The XaeroIconAtlas constructor is Xaero's private
 * layout detail, so it is validated once and a failure disables autofill for
 * the session instead of retrying every frame.
 *
 * The portrait is written bottom-up because Xaero's atlas is sampled with the
 * origin in the bottom-left corner; ICON_SIZE - 1 - y keeps that orientation
 * identical on every Minecraft version.
 */
public final class XaeroIconAtlasSource {
    private static final int ATLAS_SIZE = 1024;
    private static final int ICON_SIZE = 64;
    private static final int SIDE = ATLAS_SIZE / ICON_SIZE;
    private static final int MAX_SLOTS = SIDE * SIDE;
    private static final ResourceLocation TEXTURE_ID =
            new ResourceLocation(MobIconsAutofill.MODID, "icons");

    private DynamicTexture texture;
    private XaeroIconAtlas atlas;
    private int nextSlot;
    private boolean unavailable;

    /** Checks that the private atlas constructor still exists; called once at client setup. */
    public static boolean validate() {
        try {
            XaeroIconAtlas.class.getDeclaredConstructor(int.class, int.class, int.class);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True when no slot can be handed out any more; checked before rendering. */
    public boolean isFull() {
        return unavailable || nextSlot >= MAX_SLOTS;
    }

    public XaeroIcon issue(RgbaImage image) {
        if (unavailable || image == null) {
            return null;
        }
        try {
            ensureReady();
            if (nextSlot >= MAX_SLOTS) {
                return null;
            }
            NativeImage pixels = texture.getPixels();
            if (pixels == null) {
                return null;
            }
            int slot = nextSlot++;
            int offsetX = (slot % SIDE) * ICON_SIZE;
            int offsetY = (slot / SIDE) * ICON_SIZE;
            for (int y = 0; y < ICON_SIZE; y++) {
                int flippedY = ICON_SIZE - 1 - y;
                for (int x = 0; x < ICON_SIZE; x++) {
                    pixels.setPixelRGBA(offsetX + x, offsetY + flippedY, toAbgr(image.get(x, y)));
                }
            }
            texture.upload();
            return new XaeroIcon(atlas, offsetX, offsetY);
        } catch (Throwable failure) {
            unavailable = true;
            MobIconsAutofill.LOGGER.warn("Xaero icon atlas is unavailable; radar icon autofill stops here.", failure);
            return null;
        }
    }

    private void ensureReady() throws Exception {
        if (texture != null) {
            return;
        }
        DynamicTexture created = new DynamicTexture(ATLAS_SIZE, ATLAS_SIZE, true);
        Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, created);
        Constructor<XaeroIconAtlas> constructor =
                XaeroIconAtlas.class.getDeclaredConstructor(int.class, int.class, int.class);
        constructor.setAccessible(true);
        this.atlas = constructor.newInstance(created.getId(), ATLAS_SIZE, ICON_SIZE);
        this.texture = created;
        this.nextSlot = 0;
    }

    public void clear() {
        if (texture != null) {
            try {
                Minecraft.getInstance().getTextureManager().release(TEXTURE_ID);
            } catch (Throwable ignored) {
            }
            texture = null;
        }
        atlas = null;
        nextSlot = 0;
    }

    private static int toAbgr(int argb) {
        return (argb & 0xFF00FF00) | ((argb & 0xFF) << 16) | ((argb >>> 16) & 0xFF);
    }
}
