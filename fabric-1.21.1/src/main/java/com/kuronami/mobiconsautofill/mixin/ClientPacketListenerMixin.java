package com.kuronami.mobiconsautofill.mixin;

import com.kuronami.mobiconsautofill.command.MobIconFillCommand;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps the debug commands on the client instead of sending them to the server. */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "sendUnsignedCommand", at = @At("HEAD"), cancellable = true)
    private void mobiconsautofill$interceptUnsigned(String command, CallbackInfoReturnable<Boolean> callback) {
        if (MobIconFillCommand.handle(command)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void mobiconsautofill$intercept(String command, CallbackInfo callback) {
        if (MobIconFillCommand.handle(command)) {
            callback.cancel();
        }
    }
}
