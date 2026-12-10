package com.safhy.chataddons.mixin;

import com.safhy.chataddons.ChatHistoryStore;
import com.safhy.chataddons.ChatAddons;
import com.safhy.chataddons.CommandAliases;
import com.safhy.chataddons.CommandMacros;
import com.safhy.chataddons.UpdateChecker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void chataddons$restoreHistory(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        ChatHistoryStore.restoreInto(ChatAddons.getChat(minecraft));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void chataddons$tickClient(CallbackInfo ci) {
        CommandMacros.tick((Minecraft) (Object) this);
        CommandAliases.tick((Minecraft) (Object) this);
        UpdateChecker.tick((Minecraft) (Object) this);
    }
}
