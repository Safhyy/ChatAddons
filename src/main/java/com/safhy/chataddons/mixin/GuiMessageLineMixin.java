package com.safhy.chataddons.mixin;

import com.safhy.chataddons.AnimatedLine;
import com.safhy.chataddons.ChatAnimator;
import com.safhy.chataddons.ChatHeads;
import com.safhy.chataddons.ChatAddons;
import com.safhy.chataddons.HeadedLine;
import com.safhy.chataddons.MessageDecorator;
import net.minecraft.client.multiplayer.PlayerInfo;
//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//?} else {
/*import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
*///?}
//? if >=1.21.9 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiMessage.Line.class)
public abstract class GuiMessageLineMixin implements AnimatedLine, HeadedLine {
    @Unique
    private long chataddons$addedMs;
    @Unique
    private PlayerInfo chataddons$headOwner;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void chataddons$stampCreation(CallbackInfo ci) {
        this.chataddons$addedMs = MessageDecorator.isRefreshing() ? 0L : Util.getMillis();
        this.chataddons$headOwner = ChatHeads.claimLineOwner();
        ChatAnimator.onLineCreated();
    }

    @Override
    public long chataddons$addedMs() {
        return this.chataddons$addedMs;
    }

    @Override
    public PlayerInfo chataddons$headOwner() {
        return this.chataddons$headOwner;
    }

    @Inject(method = "tag", at = @At("HEAD"), cancellable = true)
    private void chataddons$hideIndicator(CallbackInfoReturnable<GuiMessageTag> cir) {
        if (ChatAddons.isIndicatorHidden()) {
            cir.setReturnValue(null);
        }
    }
}
