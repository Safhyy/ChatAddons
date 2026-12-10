package com.safhy.chataddons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.safhy.chataddons.ChatAnimator;
import com.safhy.chataddons.ChatHeads;
import com.safhy.chataddons.ChatHistoryStore;
import com.safhy.chataddons.ChatAddons;
import com.safhy.chataddons.JumpFlash;
import com.safhy.chataddons.MessageDecorator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.ChatComponent;
//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else {
/*import net.minecraft.client.GuiMessage;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ChatComponent.class)
public abstract class ChatHudMixin {
    @Inject(method = "addMessageToDisplayQueue", at = @At("HEAD"), cancellable = true)
    private void chataddons$filterVisibleMessage(GuiMessage message, CallbackInfo ci) {
        ChatAddons.markCountsDirty();
        if (MessageDecorator.onDisplayAdd((ChatComponent) (Object) this, message)) {
            ci.cancel();
            return;
        }
        if (!ChatAddons.matches(message) || ChatAddons.consumeRefreshSkip()) {
            ci.cancel();
            return;
        }
        this.chataddons$pinnedToTop = this.chataddons$isScrolledToTop();
        ChatHeads.beginLines(message);
        if (!MessageDecorator.isRefreshing() && !MessageDecorator.isApplyingStack()) {
            ChatAnimator.beginMessageAdd();
        }
    }

    @Inject(method = "addMessageToDisplayQueue", at = @At("RETURN"))
    private void chataddons$endLineContext(GuiMessage message, CallbackInfo ci) {
        if (this.chataddons$pinnedToTop) {
            this.chataddons$pinnedToTop = false;
            ChatHudAccessor hud = (ChatHudAccessor) this;
            int top = hud.chataddons$getVisibleMessages().size()
                    - ((ChatComponent) (Object) this).getLinesPerPage();
            if (top > hud.chataddons$getScrolledLines()) {
                hud.chataddons$setScrolledLines(top);
            }
        }
        ChatHeads.endLines();
        ChatAnimator.endMessageAdd((ChatComponent) (Object) this);
    }

    @Unique
    private boolean chataddons$pinnedToTop;

    @Unique
    private boolean chataddons$isScrolledToTop() {
        ChatComponent chat = (ChatComponent) (Object) this;
        if (!chat.isChatFocused()) {
            return false;
        }
        ChatHudAccessor hud = (ChatHudAccessor) this;
        int scrolled = hud.chataddons$getScrolledLines();
        return scrolled > 0
                && scrolled >= hud.chataddons$getVisibleMessages().size() - chat.getLinesPerPage();
    }

    @Inject(method = "addMessageToQueue", at = @At("HEAD"), cancellable = true)
    private void chataddons$redirectQueueAdd(GuiMessage message, CallbackInfo ci) {
        if (MessageDecorator.consumeSkipQueueAdd()) {
            ci.cancel();
            return;
        }
        GuiMessage replacement = MessageDecorator.consumeQueueReplacement();
        if (replacement != null) {
            ci.cancel();
            ((ChatHudAccessor) this).chataddons$addToQueue(replacement);
        }
    }

    @Inject(method = "addMessageToQueue", at = @At("TAIL"))
    private void chataddons$persistMessage(GuiMessage message, CallbackInfo ci) {
        ChatHistoryStore.append(message.content());
        ChatAddons.trimHistory((ChatComponent) (Object) this);
    }

    //? if >=26.1 {
    @WrapOperation(method = "addMessageToDisplayQueue",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/chat/GuiMessage;splitLines(Lnet/minecraft/client/gui/Font;I)Ljava/util/List;"))
    private List<FormattedCharSequence> chataddons$indentWrappedLines(GuiMessage message, Font font, int width,
                                                                     Operation<List<FormattedCharSequence>> original) {
        return MessageDecorator.indentContinuationLines(message.content(), font, width,
                reduced -> original.call(message, font, reduced));
    }
    //?}
    //? if >=1.21.9 && <26.1 {
    /*@WrapOperation(method = "addMessageToDisplayQueue",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GuiMessage;splitLines(Lnet/minecraft/client/gui/Font;I)Ljava/util/List;"))
    private List<FormattedCharSequence> chataddons$indentWrappedLines(GuiMessage message, Font font, int width,
                                                                     Operation<List<FormattedCharSequence>> original) {
        return MessageDecorator.indentContinuationLines(message.content(), font, width,
                reduced -> original.call(message, font, reduced));
    }
    *///?}
    //? if <1.21.9 {
    /*@WrapOperation(method = "addMessageToDisplayQueue",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"))
    private List<FormattedCharSequence> chataddons$indentWrappedLines(FormattedText text, int width, Font font,
                                                                      Operation<List<FormattedCharSequence>> original) {
        if (!(text instanceof Component component)) {
            return original.call(text, width, font);
        }
        return MessageDecorator.indentContinuationLines(component, font, width,
                reduced -> original.call(text, reduced, font));
    }
    *///?}

    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"))
    private void chataddons$beginRefresh(CallbackInfo ci) {
        MessageDecorator.setRefreshing(true);
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("RETURN"))
    private void chataddons$endRefresh(CallbackInfo ci) {
        MessageDecorator.setRefreshing(false);
    }

    @Unique
    private List<GuiMessage> chataddons$survivors;

    @Inject(method = "clearMessages", at = @At("HEAD"))
    private void chataddons$captureBeforeClear(boolean clearMessageHistory, CallbackInfo ci) {
        if (clearMessageHistory) {
            this.chataddons$survivors = List.copyOf(((ChatHudAccessor) this).chataddons$getMessages());
        }
    }

    @Inject(method = "clearMessages", at = @At("TAIL"))
    private void chataddons$afterClear(boolean clearMessageHistory, CallbackInfo ci) {
        if (clearMessageHistory) {
            List<GuiMessage> messages = ((ChatHudAccessor) this).chataddons$getMessages();
            for (GuiMessage line : this.chataddons$survivors) {
                messages.add(ChatHistoryStore.restoredLine(line.content()));
            }
            this.chataddons$survivors = null;
            ChatAddons.trimHistory((ChatComponent) (Object) this);
            ChatAddons.budgetedRefresh((ChatComponent) (Object) this, false);
        } else {
            ChatHistoryStore.clearFile();
            ChatAddons.markCountsDirty();
        }
    }

    @ModifyConstant(
            method = "addMessageToQueue",
            constant = @Constant(intValue = 100),
            require = 0,
            expect = 0
    )
    private int chataddons$raiseHistoryLimit(int vanillaLimit) {
        return ChatAddons.HISTORY_LIMIT;
    }

    @ModifyConstant(
            method = "addMessageToDisplayQueue",
            constant = @Constant(intValue = 100),
            require = 0,
            expect = 0
    )
    private int chataddons$raiseLineLimit(int vanillaLimit) {
        return ChatAddons.LINE_LIMIT;
    }

    //? if >=26.4 {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
    private void chataddons$pushChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
    //?}
    //? if >=26.1 && <26.4 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
    private void chataddons$pushChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
    *///?}
    //? if >=1.21.9 && <26.1 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"))
    private void chataddons$pushChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
    *///?}
    //? if <1.21.9 {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void chataddons$pushChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
    *///?}
        ChatComponent chatHud = (ChatComponent) (Object) this;
        if (chatHud.isChatFocused()) {
            ChatAddons.loadMoreIfAtTop(chatHud);
        }
        ChatAnimator.beginChatRender(graphics, chatHud);
        ChatAnimator.pushChatPose(graphics, chatHud);
    }

    //? if >=26.4 {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("RETURN"))
    private void chataddons$popChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
    //?}
    //? if >=26.1 && <26.4 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("RETURN"))
    private void chataddons$popChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
    *///?}
    //? if >=1.21.9 && <26.1 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("RETURN"))
    private void chataddons$popChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
    *///?}
    //? if <1.21.9 {
    /*@Inject(method = "render", at = @At("RETURN"))
    private void chataddons$popChatAnimation(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
    *///?}
        ChatComponent chatHud = (ChatComponent) (Object) this;
        JumpFlash.render(graphics, chatHud, Minecraft.getInstance());
        ChatHeads.render(graphics, chatHud, Minecraft.getInstance());
        ChatAnimator.popChatPose(graphics);
        ChatAnimator.endChatRender(graphics, chatHud);
    }

    @Inject(method = "getLinesPerPage", at = @At("RETURN"), cancellable = true)
    private void chataddons$renderExtraLine(CallbackInfoReturnable<Integer> cir) {
        int extra = ChatAnimator.extraLines();
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }

    //? if >=1.21.6 {
    @ModifyVariable(method = "forEachLine", at = @At("STORE"), ordinal = 0)
    private float chataddons$fadeInLine(float original, @Local GuiMessage.Line line) {
        return (float) ChatAnimator.easeLineOpacity(original, line);
    }
    //?} else {
    /*@ModifyVariable(method = "render", at = @At("STORE"), ordinal = 3)
    private double chataddons$fadeInLine(double original, @Local GuiMessage.Line line) {
        return ChatAnimator.easeLineOpacity(original, line);
    }
    *///?}
}
