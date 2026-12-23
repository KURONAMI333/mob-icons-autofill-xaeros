package com.kuronami.mobiconsautofill.mixin;

import com.kuronami.mobiconsautofill.xaero.IconFillService;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/**
 * Drives the per-frame budget and drops cached icons when the world or the
 * resource packs change. Fabric has no loader event for these, so the same
 * hooks are taken from the client itself.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Unique
    private Object mobiconsautofill$lastLevel;

    @Inject(method = "runTick", at = @At("TAIL"))
    private void mobiconsautofill$onFrame(boolean renderLevel, CallbackInfo callback) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.level != mobiconsautofill$lastLevel) {
            mobiconsautofill$lastLevel = minecraft.level;
            IconFillService.getInstance().clear();
        }
        IconFillService.getInstance().onFrame();
    }

    @Inject(method = "reloadResourcePacks", at = @At("RETURN"))
    private void mobiconsautofill$afterResourceReload(CallbackInfoReturnable<CompletableFuture<Void>> callback) {
        // RETURN is the moment the future is handed out, not the moment the
        // reload finishes. Icons made while it is still loading would survive
        // as stale entries, so clear only once the future completes.
        CompletableFuture<Void> reload = callback.getReturnValue();
        if (reload == null) {
            IconFillService.getInstance().clear();
            return;
        }
        reload.thenRun(() -> Minecraft.getInstance().execute(IconFillService.getInstance()::clear));
    }
}
