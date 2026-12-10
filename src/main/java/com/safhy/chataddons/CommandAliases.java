package com.safhy.chataddons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
//? if >=26.4 {
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.SuggestionBox;
//?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class CommandAliases {
    public static final int MAX_ALIASES = 256;
    public static final int MAX_COMMAND_LENGTH = 256;

    private static final Logger LOGGER = LoggerFactory.getLogger("ChatAddons");
    private static final Path FILE = ChatAddonsConfig.DIRECTORY.resolve("aliases.json");
    private static final String[] NODE_MAPS = {"children", "literals", "arguments"};

    private static final List<CommandAlias> ALIASES = new ArrayList<>();
    private static final Map<String, CommandNode<?>> INSTALLED = new HashMap<>();
    private static final Map<String, CommandNode<?>> DISPLACED = new HashMap<>();

    private static Object installedOn;
    private static boolean dirty = true;
    private static int expanding;
    private static Field[] nodeMaps;
    //? if >=26.4 {
    private static Field boxDispatcher;
    //?}

    public static List<CommandAlias> aliases() {
        return ALIASES;
    }

    public static CommandAlias add() {
        CommandAlias alias = new CommandAlias();
        ALIASES.add(alias);
        markDirty();
        return alias;
    }

    public static void remove(CommandAlias alias) {
        ALIASES.remove(alias);
        markDirty();
    }

    public static void markDirty() {
        dirty = true;
    }

    public static boolean isDuplicate(CommandAlias alias) {
        for (CommandAlias other : ALIASES) {
            if (other == alias) {
                return false;
            }
            if (other.name().equals(alias.name())) {
                return true;
            }
        }
        return false;
    }

    public static boolean run(ClientPacketListener connection, String command) {
        if (expanding > 0 || !ChatAddons.isAliasesEnabled() || command == null) {
            return false;
        }
        String trimmed = command.stripLeading();
        int space = trimmed.indexOf(' ');
        CommandAlias alias = find(space < 0 ? trimmed : trimmed.substring(0, space));
        if (alias == null) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        String player = minecraft.getUser() != null ? minecraft.getUser().getName() : "";
        String expanded = alias.expand(space < 0 ? "" : trimmed.substring(space + 1), player);
        if (expanded.isEmpty()) {
            return false;
        }
        expanding++;
        try {
            connection.sendCommand(expanded);
        } finally {
            expanding--;
        }
        return true;
    }

    private static CommandAlias find(String name) {
        if (name.isEmpty()) {
            return null;
        }
        for (CommandAlias alias : ALIASES) {
            if (alias.isUsable() && alias.name().equals(name)) {
                return alias;
            }
        }
        return null;
    }

    public static void tick(Minecraft minecraft) {
        CommandDispatcher<?> dispatcher = minecraft == null ? null : currentDispatcher(minecraft);
        if (dispatcher == null) {
            if (installedOn != null) {
                installedOn = null;
                INSTALLED.clear();
                DISPLACED.clear();
            }
            return;
        }
        if (dispatcher != installedOn) {
            installedOn = dispatcher;
            INSTALLED.clear();
            DISPLACED.clear();
            dirty = true;
        }
        if (dirty) {
            dirty = false;
            try {
                install(dispatcher.getRoot());
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOGGER.warn("[ChatAddons] Could not register command aliases", e);
            }
        }
    }

    private static CommandDispatcher<?> currentDispatcher(Minecraft minecraft) {
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null) {
            return null;
        }
        //? if >=26.4 {
        SuggestionBox box = connection.commandSuggestions();
        if (box == null || box == SuggestionBox.EMPTY) {
            return null;
        }
        try {
            if (boxDispatcher == null) {
                Field field = CommandBox.class.getDeclaredField("dispatcher");
                field.setAccessible(true);
                boxDispatcher = field;
            }
            return (CommandDispatcher<?>) boxDispatcher.get(box);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
        //?} else {
        /*return connection.getCommands();
        *///?}
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void install(RootCommandNode<?> root) throws ReflectiveOperationException {
        RootCommandNode rawRoot = root;
        for (String name : INSTALLED.keySet()) {
            removeChild(root, name);
            CommandNode<?> original = DISPLACED.remove(name);
            if (original != null) {
                rawRoot.addChild(original);
            }
        }
        INSTALLED.clear();
        if (!ChatAddons.isAliasesEnabled()) {
            return;
        }
        Set<String> seen = new HashSet<>();
        for (CommandAlias alias : ALIASES) {
            if (!alias.isUsable() || !seen.add(alias.name())) {
                continue;
            }
            CommandNode<?> existing = root.getChild(alias.name());
            if (existing != null) {
                DISPLACED.put(alias.name(), existing);
                removeChild(root, alias.name());
            }
            CommandNode<Object> node = build(alias);
            rawRoot.addChild(node);
            INSTALLED.put(alias.name(), node);
        }
    }

    private static void removeChild(CommandNode<?> parent, String name) throws ReflectiveOperationException {
        if (nodeMaps == null) {
            Field[] fields = new Field[NODE_MAPS.length];
            for (int i = 0; i < NODE_MAPS.length; i++) {
                fields[i] = CommandNode.class.getDeclaredField(NODE_MAPS[i]);
                fields[i].setAccessible(true);
            }
            nodeMaps = fields;
        }
        for (Field field : nodeMaps) {
            ((Map<?, ?>) field.get(parent)).remove(name);
        }
    }

    private static CommandNode<Object> build(CommandAlias alias) {
        LiteralArgumentBuilder<Object> literal = LiteralArgumentBuilder.literal(alias.name());
        literal.executes(context -> 1);
        int count = alias.argumentCount();
        if (count == 0) {
            literal.then(RequiredArgumentBuilder.<Object, String>argument("args", StringArgumentType.greedyString())
                    .executes(context -> 1));
            return literal.build();
        }
        RequiredArgumentBuilder<Object, String> next = null;
        for (int i = count - 1; i >= 0; i--) {
            RequiredArgumentBuilder<Object, String> argument = RequiredArgumentBuilder.argument("arg" + (i + 1),
                    i == count - 1 ? StringArgumentType.greedyString() : AliasWordArgument.INSTANCE);
            argument.executes(context -> 1);
            SuggestionProvider<Object> suggestions = suggestions(alias.argument(i), i < count - 1);
            if (suggestions != null) {
                argument.suggests(suggestions);
            }
            if (next != null) {
                argument.then(next);
            }
            next = argument;
        }
        literal.then(next);
        return literal.build();
    }

    private static SuggestionProvider<Object> suggestions(CommandAlias.Argument argument, boolean singleWord) {
        return switch (argument.completion()) {
            case NONE -> null;
            case PLAYERS -> (context, builder) -> {
                ClientPacketListener connection = Minecraft.getInstance().getConnection();
                if (connection != null) {
                    String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
                    for (PlayerInfo info : connection.getOnlinePlayers()) {
                        String name = ChatHeads.profileName(info);
                        if (name.toLowerCase(Locale.ROOT).startsWith(typed)) {
                            builder.suggest(name);
                        }
                    }
                }
                return builder.buildFuture();
            };
            case CUSTOM -> {
                List<String> values = argument.suggestions(singleWord);
                yield (context, builder) -> {
                    String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
                    for (String value : values) {
                        if (value.toLowerCase(Locale.ROOT).startsWith(typed)) {
                            builder.suggest(value);
                        }
                    }
                    return builder.buildFuture();
                };
            }
        };
    }

    public static void load() {
        ALIASES.clear();
        markDirty();
        if (!Files.isRegularFile(FILE)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonArray()) {
                return;
            }
            for (JsonElement element : root.getAsJsonArray()) {
                if (!element.isJsonObject() || ALIASES.size() >= MAX_ALIASES) {
                    continue;
                }
                JsonObject object = element.getAsJsonObject();
                CommandAlias alias = new CommandAlias();
                alias.setName(string(object, "name"));
                alias.setCommand(string(object, "command"));
                JsonElement arguments = object.get("arguments");
                if (arguments != null && arguments.isJsonArray()) {
                    int index = 0;
                    for (JsonElement entry : arguments.getAsJsonArray()) {
                        if (index >= CommandAlias.MAX_ARGUMENTS || !entry.isJsonObject()) {
                            break;
                        }
                        CommandAlias.Argument argument = alias.argument(index++);
                        argument.setCompletion(CommandAlias.Completion.byName(string(entry.getAsJsonObject(), "completion")));
                        argument.setValues(string(entry.getAsJsonObject(), "values"));
                    }
                }
                ALIASES.add(alias);
            }
        } catch (Exception e) {
            LOGGER.warn("[ChatAddons] Could not read command aliases", e);
        }
    }

    public static void save() {
        markDirty();
        JsonArray array = new JsonArray();
        for (CommandAlias alias : ALIASES) {
            if (alias.name().isBlank() && alias.command().isBlank()) {
                continue;
            }
            JsonObject object = new JsonObject();
            object.addProperty("name", alias.name());
            object.addProperty("command", alias.command());
            JsonArray arguments = new JsonArray();
            for (CommandAlias.Argument argument : alias.arguments()) {
                JsonObject entry = new JsonObject();
                entry.addProperty("completion", argument.completion().name().toLowerCase(Locale.ROOT));
                entry.addProperty("values", argument.values());
                arguments.add(entry);
            }
            object.add("arguments", arguments);
            array.add(object);
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                writer.write(array.toString());
            }
        } catch (IOException e) {
            LOGGER.warn("[ChatAddons] Could not save command aliases", e);
        }
    }

    private static String string(JsonObject object, String name) {
        JsonElement element = object.get(name);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : "";
    }

    private CommandAliases() {
    }
}
