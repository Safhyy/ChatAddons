package com.safhy.chataddons;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;

public final class StyledText {
    public static void forEachRun(Component content, BiConsumer<Style, String> consumer) {
        //? if >=26.4 {
        content.visitUnbounded((style, text) -> {
            consumer.accept(style, text);
            return Optional.empty();
        }, Style.EMPTY);
        //?} else {
        /*content.visit((style, text) -> {
            consumer.accept(style, text);
            return Optional.empty();
        }, Style.EMPTY);
        *///?}
    }

    public static Component resolveLegacyCodes(Component content) {
        if (content.getString().indexOf(ChatFormatting.PREFIX_CODE) < 0) {
            return content;
        }
        MutableComponent out = Component.empty();
        StringBuilder run = new StringBuilder();
        Style[] current = {null};
        StringDecomposer.iterateFormatted(content, Style.EMPTY, (index, style, codePoint) -> {
            if (current[0] != null && !style.equals(current[0])) {
                out.append(Component.literal(run.toString()).setStyle(current[0]));
                run.setLength(0);
            }
            current[0] = style;
            run.appendCodePoint(codePoint);
            return true;
        });
        if (current[0] != null && !run.isEmpty()) {
            out.append(Component.literal(run.toString()).setStyle(current[0]));
        }
        return out;
    }

    public static Component restyleRanges(Component content, int[] ranges, UnaryOperator<Style> decorate) {
        MutableComponent out = Component.empty();
        int[] offset = {0};
        forEachRun(content, (style, text) -> {
            int base = offset[0];
            offset[0] += text.length();
            int pos = 0;
            for (int r = 0; r < ranges.length; r += 2) {
                int from = Math.max(ranges[r] - base, pos);
                int to = Math.min(ranges[r + 1] - base, text.length());
                if (to <= from || from >= text.length()) {
                    continue;
                }
                if (from > pos) {
                    out.append(Component.literal(text.substring(pos, from)).setStyle(style));
                }
                out.append(Component.literal(text.substring(from, to)).setStyle(decorate.apply(style)));
                pos = to;
            }
            if (pos < text.length()) {
                out.append(Component.literal(text.substring(pos)).setStyle(style));
            }
        });
        return out;
    }

    private StyledText() {
    }
}
