package com.safhy.chataddons;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ChatAddonsConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("ChatAddons");
    private static final String LEGACY_DIRECTORY = "chatlookup";
    public static final Path DIRECTORY = resolveDirectory();
    private static final Path FILE = DIRECTORY.resolve("settings.properties");

    private static Path resolveDirectory() {
        Path config = FabricLoader.getInstance().getConfigDir();
        Path directory = config.resolve("chataddons");
        Path legacy = config.resolve(LEGACY_DIRECTORY);
        if (Files.exists(directory) || !Files.isDirectory(legacy)) {
            return directory;
        }
        try {
            Files.createDirectories(directory);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(legacy)) {
                for (Path file : files) {
                    if (Files.isRegularFile(file)) {
                        Files.copy(file, directory.resolve(file.getFileName().toString()));
                    }
                }
            }
            LOGGER.info("[ChatAddons] Migrated settings from config/{}", LEGACY_DIRECTORY);
        } catch (IOException e) {
            LOGGER.warn("[ChatAddons] Could not migrate settings from config/{}", LEGACY_DIRECTORY, e);
        }
        return directory;
    }

    public static void load() {
        if (!Files.isRegularFile(FILE)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            properties.load(in);
        } catch (IOException e) {
            LOGGER.warn("[ChatAddons] Could not read settings", e);
            return;
        }
        ChatAddons.initFromConfig(properties);
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("regex_mode", Boolean.toString(ChatAddons.isRegexMode()));
        properties.setProperty("highlight_matches", Boolean.toString(ChatAddons.isHighlightEnabled()));
        properties.setProperty("stack_messages", Boolean.toString(ChatAddons.isStackingEnabled()));
        properties.setProperty("stack_consecutive_only", Boolean.toString(ChatAddons.isStackConsecutiveOnly()));
        properties.setProperty("show_timestamps", Boolean.toString(ChatAddons.isTimestampsEnabled()));
        properties.setProperty("anim_chat_open", Boolean.toString(ChatAddons.isChatOpenAnimation()));
        properties.setProperty("anim_input_open", Boolean.toString(ChatAddons.isInputOpenAnimation()));
        properties.setProperty("anim_message_slide", Boolean.toString(ChatAddons.isMessageSlideAnimation()));
        properties.setProperty("anim_message_fade", Boolean.toString(ChatAddons.isMessageFadeAnimation()));
        properties.setProperty("anim_suggestion_scroll", Boolean.toString(ChatAddons.isSuggestionScrollAnimation()));
        properties.setProperty("scroll_smoothness", Integer.toString(ChatAddons.getScrollSmoothness()));
        properties.setProperty("smooth_scroll", Boolean.toString(ChatAddons.isSmoothScrollEnabled()));
        properties.setProperty("hide_indicator_line", Boolean.toString(ChatAddons.isIndicatorHidden()));
        properties.setProperty("chat_heads", Boolean.toString(ChatAddons.isHeadsEnabled()));
        properties.setProperty("timestamp_12h", Boolean.toString(ChatAddons.isTwelveHourClock()));
        properties.setProperty("save_history", Boolean.toString(ChatAddons.isHistorySaveEnabled()));
        properties.setProperty("copy_messages", Boolean.toString(ChatAddons.isCopyEnabled()));
        properties.setProperty("copy_strip_timestamp", Boolean.toString(ChatAddons.isCopyStripTimestamp()));
        properties.setProperty("copy_strip_counter", Boolean.toString(ChatAddons.isCopyStripCounter()));
        properties.setProperty("mention_detector", Boolean.toString(ChatAddons.isMentionEnabled()));
        properties.setProperty("mention_sound", Boolean.toString(ChatAddons.isMentionSoundEnabled()));
        properties.setProperty("mention_highlight", Boolean.toString(ChatAddons.isMentionHighlightEnabled()));
        properties.setProperty("mention_bold", Boolean.toString(ChatAddons.isMentionBold()));
        properties.setProperty("mention_italic", Boolean.toString(ChatAddons.isMentionItalic()));
        properties.setProperty("mention_underline", Boolean.toString(ChatAddons.isMentionUnderline()));
        properties.setProperty("mention_strikethrough", Boolean.toString(ChatAddons.isMentionStrikethrough()));
        properties.setProperty("invert_search", Boolean.toString(ChatAddons.isInvertSearch()));
        properties.setProperty("invert_button", Boolean.toString(ChatAddons.isInvertButtonVisible()));
        properties.setProperty("math_preview", Boolean.toString(ChatAddons.isMathPreviewEnabled()));
        properties.setProperty("chat_scrollbar", Boolean.toString(ChatAddons.isScrollbarEnabled()));
        properties.setProperty("jump_to_context", Boolean.toString(ChatAddons.isJumpButtonEnabled()));
        properties.setProperty("jump_flash", Boolean.toString(ChatAddons.isJumpFlashEnabled()));
        properties.setProperty("copy_multi", Boolean.toString(ChatAddons.isMultiCopyEnabled()));
        properties.setProperty("copy_hint", Boolean.toString(ChatAddons.isCopyHintEnabled()));
        properties.setProperty("word_highlight", Boolean.toString(ChatAddons.isWordHighlightEnabled()));
        properties.setProperty("command_macros", Boolean.toString(ChatAddons.isMacrosEnabled()));
        properties.setProperty("command_aliases", Boolean.toString(ChatAddons.isAliasesEnabled()));
        properties.setProperty("max_chat_height", Integer.toString(ChatAddons.getMaxChatHeight()));
        properties.setProperty("update_check", Boolean.toString(ChatAddons.isUpdateCheckEnabled()));
        properties.setProperty("timestamp_color", String.format("#%06X", ChatAddons.getTimestampColor()));
        properties.setProperty("stack_color", String.format("#%06X", ChatAddons.getStackColor()));
        properties.setProperty("highlight_color", String.format("#%06X", ChatAddons.getHighlightColor()));
        properties.setProperty("mention_color", String.format("#%06X", ChatAddons.getMentionColor()));
        properties.setProperty("copy_border_color", String.format("#%06X", ChatAddons.getCopyBorderColor()));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                properties.store(out, "ChatAddons settings");
            }
        } catch (IOException e) {
            LOGGER.warn("[ChatAddons] Could not save settings", e);
        }
    }

    private ChatAddonsConfig() {
    }
}
