package com.safhy.chataddons.mixin;

import net.minecraft.client.gui.components.ChatComponent;
//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} else {
/*import net.minecraft.client.GuiMessage;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(ChatComponent.class)
public interface ChatHudAccessor {
    @Accessor("allMessages")
    List<GuiMessage> chataddons$getMessages();

    @Accessor("trimmedMessages")
    List<GuiMessage.Line> chataddons$getVisibleMessages();

    @Accessor("chatScrollbarPos")
    int chataddons$getScrolledLines();

    @Accessor("chatScrollbarPos")
    void chataddons$setScrolledLines(int lines);

    @Invoker("rescaleChat")
    void chataddons$refresh();

    @Invoker("addMessageToDisplayQueue")
    void chataddons$addToDisplay(GuiMessage message);

    @Invoker("addMessageToQueue")
    void chataddons$addToQueue(GuiMessage message);

    @Invoker("getScale")
    double chataddons$getChatScale();

    @Invoker("getWidth")
    int chataddons$getWidth();

    @Invoker("getLineHeight")
    int chataddons$getLineHeight();
}
