package com.safhy.chataddons.mixin;

import com.safhy.chataddons.CommandAliases;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void chataddons$expandAlias(String command, CallbackInfo ci) {
        if (CommandAliases.run((ClientPacketListener) (Object) this, command)) {
            ci.cancel();
        }
    }
}
