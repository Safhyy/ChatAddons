package com.safhy.chataddons;

import com.safhy.chataddons.mixin.ChatHudAccessor;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.ChatComponent;
//? if >=1.21.9 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}

public final class ChatAnimator {
    private static final long FADE_IN_MS = 150;
    private static final long OPEN_SLIDE_MS = 170;
    private static final float OPEN_RISE = 8.0f;
    private static final float REFERENCE_WINDOW_HEIGHT = 1080.0f;
    private static final float OVERSHOOT = 1.70158f;
    private static final float MAX_SCROLL_PAGES = 3.0f;
    private static final double SMOOTHING_STEP_MS = 50.0;
    private static final float SNAP_LINES = 0.01f;
    private static final int CHAT_OFFSET_FROM_BOTTOM = 40;

    private static boolean countingLines;
    private static int newLines;
    private static boolean chatPosePushed;
    private static boolean chatOpen;
    private static boolean openSlideActive;
    private static long chatOpenedAt;

    private static float scrollLines;
    private static long scrollStampMs;
    private static int scrollStartPos = -1;

    private static int renderTarget;
    private static float renderShift;
    private static int restorePos = -1;
    private static boolean extraLine;
    private static boolean chatClipped;

    public static void beginMessageAdd() {
        countingLines = true;
        newLines = 0;
    }

    public static void onLineCreated() {
        if (countingLines) {
            newLines++;
        }
    }

    public static void endMessageAdd(ChatComponent chatHud) {
        if (!countingLines) {
            return;
        }
        countingLines = false;
        if (newLines > 0 && ChatAddons.isMessageSlideAnimation()
                && ((ChatHudAccessor) chatHud).chataddons$getScrolledLines() == 0) {
            addScrollOffset(chatHud, newLines);
        }
    }

    public static void onChatScreenOpened(Minecraft minecraft) {
        if (chatOpen) {
            return;
        }
        chatOpen = true;
        openSlideActive = minecraft.player == null || !minecraft.player.isSleeping();
        chatOpenedAt = Util.getMillis();
    }

    public static void onChatScreenClosed() {
        chatOpen = false;
        resetScroll();
    }

    public static void beginUserScroll(ChatComponent chatHud) {
        scrollStartPos = ((ChatHudAccessor) chatHud).chataddons$getScrolledLines();
    }

    public static void endUserScroll(ChatComponent chatHud) {
        if (scrollStartPos < 0) {
            return;
        }
        int moved = ((ChatHudAccessor) chatHud).chataddons$getScrolledLines() - scrollStartPos;
        scrollStartPos = -1;
        if (moved != 0 && ChatAddons.isSmoothScrollEnabled()) {
            addScrollOffset(chatHud, -moved);
        }
    }

    private static void addScrollOffset(ChatComponent chatHud, float lines) {
        float limit = Math.max(1, chatHud.getLinesPerPage()) * MAX_SCROLL_PAGES;
        scrollLines = Math.clamp(currentScrollLines() + lines, -limit, limit);
        scrollStampMs = Util.getMillis();
    }

    public static void resetScroll() {
        scrollLines = 0;
        scrollStartPos = -1;
    }

    private static float currentScrollLines() {
        if (scrollLines == 0) {
            return 0;
        }
        float remaining = smoothRemaining(scrollLines, scrollStampMs);
        if (remaining == 0) {
            scrollLines = 0;
        }
        return remaining;
    }

    public static float smoothRemaining(float start, long startMs) {
        double smoothness = ChatAddons.getScrollSmoothness() / 100.0;
        if (start == 0 || smoothness <= 0) {
            return 0;
        }
        long age = Math.max(0, Util.getMillis() - startMs);
        float remaining = start * (float) Math.pow(smoothness, age / SMOOTHING_STEP_MS);
        return Math.abs(remaining) < SNAP_LINES ? 0 : remaining;
    }

    private static float visualScrollOffset(ChatComponent chatHud) {
        float offset = currentScrollLines();
        if (offset == 0) {
            return 0;
        }
        int target = ((ChatHudAccessor) chatHud).chataddons$getScrolledLines();
        return Math.max(0.0f, target + offset) - target;
    }

    public static float visualScrollPosition(ChatComponent chatHud) {
        return ((ChatHudAccessor) chatHud).chataddons$getScrolledLines() + visualScrollOffset(chatHud);
    }

    public static int extraLines() {
        return extraLine ? 1 : 0;
    }

    private static float linePixels(ChatComponent chatHud) {
        ChatHudAccessor accessor = (ChatHudAccessor) chatHud;
        return (float) (accessor.chataddons$getLineHeight() * accessor.chataddons$getChatScale());
    }

    //? if >=26.1 {
    public static void beginChatRender(GuiGraphicsExtractor graphics, ChatComponent chatHud) {
    //?} else {
    /*public static void beginChatRender(GuiGraphics graphics, ChatComponent chatHud) {
    *///?}
        ChatHudAccessor accessor = (ChatHudAccessor) chatHud;
        extraLine = false;
        if (restorePos >= 0) {
            accessor.chataddons$setScrolledLines(restorePos);
            restorePos = -1;
        }
        renderTarget = accessor.chataddons$getScrolledLines();
        renderShift = 0;
        float offset = visualScrollOffset(chatHud);
        if (offset == 0) {
            return;
        }
        float visual = renderTarget + offset;
        int base = (int) Math.floor(visual);
        renderShift = visual - base;
        enableChatClip(graphics, chatHud);
        restorePos = renderTarget;
        accessor.chataddons$setScrolledLines(base);
        extraLine = true;
    }

    //? if >=26.1 {
    public static void endChatRender(GuiGraphicsExtractor graphics, ChatComponent chatHud) {
    //?} else {
    /*public static void endChatRender(GuiGraphics graphics, ChatComponent chatHud) {
    *///?}
        extraLine = false;
        renderShift = 0;
        if (restorePos >= 0) {
            ((ChatHudAccessor) chatHud).chataddons$setScrolledLines(restorePos);
            restorePos = -1;
        }
        disableChatClip(graphics);
    }

    //? if >=26.1 {
    public static void clipOverlays(GuiGraphicsExtractor graphics, ChatComponent chatHud, Runnable draw) {
    //?} else {
    /*public static void clipOverlays(GuiGraphics graphics, ChatComponent chatHud, Runnable draw) {
    *///?}
        if (visualScrollOffset(chatHud) == 0) {
            draw.run();
            return;
        }
        enableChatClip(graphics, chatHud);
        try {
            draw.run();
        } finally {
            disableChatClip(graphics);
        }
    }

    //? if >=26.1 {
    private static void enableChatClip(GuiGraphicsExtractor graphics, ChatComponent chatHud) {
    //?} else {
    /*private static void enableChatClip(GuiGraphics graphics, ChatComponent chatHud) {
    *///?}
        double scale = ((ChatHudAccessor) chatHud).chataddons$getChatScale();
        double bottom = Math.floor((graphics.guiHeight() - CHAT_OFFSET_FROM_BOTTOM) / scale) * scale;
        double top = bottom - chatHud.getLinesPerPage() * linePixels(chatHud);
        graphics.enableScissor(0, (int) Math.floor(top), graphics.guiWidth(), (int) Math.ceil(bottom));
        chatClipped = true;
    }

    //? if >=26.1 {
    private static void disableChatClip(GuiGraphicsExtractor graphics) {
    //?} else {
    /*private static void disableChatClip(GuiGraphics graphics) {
    *///?}
        if (chatClipped) {
            chatClipped = false;
            graphics.disableScissor();
        }
    }

    //? if >=26.1 {
    public static void pushChatPose(GuiGraphicsExtractor graphics, ChatComponent chatHud) {
    //?} else {
    /*public static void pushChatPose(GuiGraphics graphics, ChatComponent chatHud) {
    *///?}
        float displacement = openSlide(chatHud) + renderShift * linePixels(chatHud);
        float indent = (float) (JumpToContext.contentShift()
                * ((ChatHudAccessor) chatHud).chataddons$getChatScale());
        chatPosePushed = displacement != 0 || indent != 0;
        if (chatPosePushed) {
            //? if >=1.21.6 {
            graphics.pose().pushMatrix();
            graphics.pose().translate(indent, displacement);
            //?} else {
            /*graphics.pose().pushPose();
            graphics.pose().translate(indent, displacement, 0);
            *///?}
        }
    }

    //? if >=26.1 {
    public static void popChatPose(GuiGraphicsExtractor graphics) {
    //?} else {
    /*public static void popChatPose(GuiGraphics graphics) {
    *///?}
        if (chatPosePushed) {
            chatPosePushed = false;
            //? if >=1.21.6 {
            graphics.pose().popMatrix();
            //?} else {
            /*graphics.pose().popPose();
            *///?}
        }
    }

    public static float chatDisplacement(ChatComponent chatHud) {
        return openSlide(chatHud) + visualScrollOffset(chatHud) * linePixels(chatHud);
    }

    private static float openSlide(ChatComponent chatHud) {
        if (!ChatAddons.isChatOpenAnimation() || !chatHud.isChatFocused()) {
            return 0;
        }
        return openOffset(Minecraft.getInstance());
    }

    public static double easeLineOpacity(double original, Object line) {
        if (!ChatAddons.isMessageFadeAnimation()) {
            return original;
        }
        long age = Util.getMillis() - ((AnimatedLine) line).chataddons$addedMs();
        double visible = original * Math.min(Math.max(age, 0) / (double) FADE_IN_MS, 1.0);
        double wave = Math.sin(visible * Math.PI / 2.0);
        return wave * wave;
    }

    //? if >=26.1 {
    public static void wrapField(GuiGraphicsExtractor graphics, Minecraft minecraft, Runnable draw) {
    //?} else {
    /*public static void wrapField(GuiGraphics graphics, Minecraft minecraft, Runnable draw) {
    *///?}
        float displacement = ChatAddons.isInputOpenAnimation() ? openOffset(minecraft) : 0;
        if (displacement == 0) {
            draw.run();
            return;
        }
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().translate(0, displacement);
        draw.run();
        graphics.pose().popMatrix();
        //?} else {
        /*graphics.pose().pushPose();
        graphics.pose().translate(0, displacement, 0);
        draw.run();
        graphics.pose().popPose();
        *///?}
    }

    private static float openOffset(Minecraft minecraft) {
        if (minecraft == null || !openSlideActive) {
            return 0;
        }
        long elapsed = Util.getMillis() - chatOpenedAt;
        if (elapsed >= OPEN_SLIDE_MS) {
            openSlideActive = false;
            return 0;
        }
        float progress = Math.max(elapsed, 0) / (float) OPEN_SLIDE_MS;
        float remaining = 1.0f - easeOutBack(progress);
        return remaining * OPEN_RISE * minecraft.getWindow().getHeight() / REFERENCE_WINDOW_HEIGHT;
    }

    private static float easeOutBack(float t) {
        float u = t - 1.0f;
        return 1.0f + (OVERSHOOT + 1.0f) * u * u * u + OVERSHOOT * u * u;
    }

    private ChatAnimator() {
    }
}
