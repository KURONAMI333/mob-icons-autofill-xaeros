package com.kuronami.mobiconsautofill.mixin;

import com.kuronami.mobiconsautofill.xaero.IconFillService;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.common.icon.XaeroIcon;
import xaero.hud.minimap.radar.icon.RadarIconManager;
import xaero.hud.minimap.radar.icon.cache.id.variant.RadarIconVariantHandler;
import xaero.hud.minimap.radar.icon.definition.RadarIconDefinitionManager;

/** Observes Xaero's icon decision and only replaces a missing result. */
@Mixin(value = RadarIconManager.class, remap = false)
public abstract class RadarIconManagerMixin {
    @Shadow
    private boolean canPrerender;

    @Shadow
    @Final
    private RadarIconDefinitionManager definitionManager;

    @Shadow
    @Final
    private RadarIconVariantHandler variantHandler;

    @Inject(method = "get", at = @At("RETURN"), cancellable = true, require = 1)
    private void mobiconsautofill$afterGet(Entity entity, float partialTick, boolean first, boolean second,
            GuiGraphics guiGraphics, RenderTarget renderTarget,
            CallbackInfoReturnable<XaeroIcon> callback) {
        XaeroIcon replacement = IconFillService.onRadarIcon(entity, callback.getReturnValue(),
                this.canPrerender, this.definitionManager, this.variantHandler);
        if (replacement != null) {
            callback.setReturnValue(replacement);
        }
    }
}
