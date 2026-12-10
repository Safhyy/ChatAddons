package com.safhy.chataddons;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Locale;

public final class MentionDetector {

    public static Component process(Component content) {
        if (!ChatAddons.isMentionEnabled()) {
            return content;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getUser() == null) {
            return content;
        }
        String name = minecraft.getUser().getName();
        if (name == null || name.length() < 3) {
            return content;
        }

        Component resolved = StyledText.resolveLegacyCodes(content);
        String lower = resolved.getString().toLowerCase(Locale.ROOT);
        String needle = name.toLowerCase(Locale.ROOT);

        if (needle.equals(firstToken(lower))) {
            return content;
        }

        IntArrayList ranges = new IntArrayList();
        int i = 0;
        while ((i = lower.indexOf(needle, i)) >= 0) {
            int end = i + needle.length();
            boolean startOk = i == 0 || !isNameChar(lower.charAt(i - 1));
            boolean endOk = end == lower.length() || !isNameChar(lower.charAt(end));
            if (startOk && endOk) {
                ranges.add(i);
                ranges.add(end);
            }
            i = end;
        }
        if (ranges.isEmpty()) {
            return content;
        }

        if (ChatAddons.isMentionSoundEnabled()) {
            UiSounds.ping(minecraft);
        }
        if (!ChatAddons.isMentionHighlightEnabled() && !ChatAddons.hasMentionFormatting()) {
            return content;
        }
        return StyledText.restyleRanges(resolved, ranges.toIntArray(), MentionDetector::decorate);
    }

    private static Style decorate(Style style) {
        Style styled = style;
        if (ChatAddons.isMentionHighlightEnabled()) {
            styled = styled.withColor(TextColor.fromRgb(ChatAddons.getMentionColor()));
        }
        if (ChatAddons.isMentionBold()) {
            styled = styled.withBold(true);
        }
        if (ChatAddons.isMentionItalic()) {
            styled = styled.withItalic(true);
        }
        if (ChatAddons.isMentionUnderline()) {
            styled = styled.withUnderlined(true);
        }
        if (ChatAddons.isMentionStrikethrough()) {
            styled = styled.withStrikethrough(true);
        }
        return styled;
    }

    private static String firstToken(String lower) {
        int start = 0;
        int length = lower.length();
        while (start < length && !isNameChar(lower.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < length && isNameChar(lower.charAt(end))) {
            end++;
        }
        return end > start ? lower.substring(start, end) : "";
    }

    private static boolean isNameChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
    }

    private MentionDetector() {
    }
}
