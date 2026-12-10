package com.safhy.chataddons;

import com.safhy.chataddons.mixin.CommandSuggestionsAccessor;
import com.safhy.chataddons.mixin.SuggestionsListAccessor;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.renderer.Rect2i;
//? if >=1.21.9 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}

public final class SuggestionAnimator {
    private static final int ROW_HEIGHT = 12;

    private static Object trackedList;
    private static int trackedOffset;
    private static float rows;
    private static long rowsStampMs;

    private static int restoreOffset = -1;
    private static int restoreLimit = -1;
    private static boolean pushed;
    private static boolean clipped;

    //? if >=26.1 {
    public static void begin(GuiGraphicsExtractor graphics, CommandSuggestions suggestions) {
    //?} else {
    /*public static void begin(GuiGraphics graphics, CommandSuggestions suggestions) {
    *///?}
        CommandSuggestionsAccessor outer = (CommandSuggestionsAccessor) suggestions;
        CommandSuggestions.SuggestionsList list = outer.chataddons$getSuggestions();
        if (list == null) {
            trackedList = null;
            rows = 0;
            return;
        }
        SuggestionsListAccessor inner = (SuggestionsListAccessor) list;
        int offset = inner.chataddons$getOffset();
        if (list != trackedList) {
            trackedList = list;
            trackedOffset = offset;
            rows = 0;
            return;
        }
        if (offset != trackedOffset) {
            rows = ChatAddons.isSuggestionScrollAnimation()
                    ? ChatAnimator.smoothRemaining(rows, rowsStampMs) + trackedOffset - offset
                    : 0;
            rowsStampMs = Util.getMillis();
            trackedOffset = offset;
        }
        float remaining = ChatAnimator.smoothRemaining(rows, rowsStampMs);
        if (remaining == 0) {
            rows = 0;
            return;
        }

        int limit = outer.chataddons$getLineLimit();
        int size = inner.chataddons$getSuggestionList().size();
        int visibleRows = Math.min(size, limit);
        float visual = Math.clamp(offset + remaining, 0.0f, (float) Math.max(0, size - visibleRows));
        int base = (int) Math.floor(visual);
        float shift = visual - base;
        if (base == offset && shift == 0) {
            return;
        }

        Rect2i rect = inner.chataddons$getRect();
        graphics.enableScissor(rect.getX(), rect.getY(), rect.getX() + rect.getWidth(), rect.getY() + rect.getHeight());
        clipped = true;
        restoreOffset = offset;
        inner.chataddons$setOffset(base);
        if (shift > 0 && base + visibleRows < size) {
            restoreLimit = limit;
            outer.chataddons$setLineLimit(limit + 1);
        }
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0f, -shift * ROW_HEIGHT);
        //?} else {
        /*graphics.pose().pushPose();
        graphics.pose().translate(0.0f, -shift * ROW_HEIGHT, 0.0f);
        *///?}
        pushed = true;
    }

    //? if >=26.1 {
    public static void end(GuiGraphicsExtractor graphics, CommandSuggestions suggestions) {
    //?} else {
    /*public static void end(GuiGraphics graphics, CommandSuggestions suggestions) {
    *///?}
        CommandSuggestionsAccessor outer = (CommandSuggestionsAccessor) suggestions;
        if (pushed) {
            pushed = false;
            //? if >=1.21.6 {
            graphics.pose().popMatrix();
            //?} else {
            /*graphics.pose().popPose();
            *///?}
        }
        if (restoreLimit >= 0) {
            outer.chataddons$setLineLimit(restoreLimit);
            restoreLimit = -1;
        }
        CommandSuggestions.SuggestionsList list = outer.chataddons$getSuggestions();
        if (restoreOffset >= 0) {
            if (list != null) {
                ((SuggestionsListAccessor) list).chataddons$setOffset(restoreOffset);
            }
            restoreOffset = -1;
        }
        if (clipped) {
            clipped = false;
            graphics.disableScissor();
        }
    }

    private SuggestionAnimator() {
    }
}
