package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;
import com.kuronami.mobiconsautofill.capture.CapturingBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

import java.util.List;

/** Renders one entity into a capturing buffer with a neutral pose. */
public final class EntityPortraitRenderer {
    private EntityPortraitRenderer() {
    }

    public static CaptureResult capture(LivingEntity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        if (minecraft.level == null || dispatcher.camera == null) {
            return null;
        }
        float eyeY = entity.getEyeHeight(Pose.STANDING);
        float height = entity.getDimensions(Pose.STANDING).height();
        CapturingBufferSource buffer = new CapturingBufferSource();
        EntityStateSnapshot snapshot = new EntityStateSnapshot(entity);
        try {
            snapshot.apply();
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 0.0F, new PoseStack(), buffer,
                    LightTexture.FULL_BRIGHT);
        } finally {
            buffer.finish();
            snapshot.restore();
        }
        List<CapturedQuad> quads = buffer.quads();
        if (quads.isEmpty()) {
            return null;
        }
        return new CaptureResult(quads, Bounds.of(quads), eyeY, height);
    }
}
