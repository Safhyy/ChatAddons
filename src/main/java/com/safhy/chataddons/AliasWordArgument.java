package com.safhy.chataddons;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;

import java.util.Collection;
import java.util.List;

public final class AliasWordArgument implements ArgumentType<String> {
    public static final AliasWordArgument INSTANCE = new AliasWordArgument();

    private static final Collection<String> EXAMPLES = List.of("word", "minecraft:stone", "@p");

    @Override
    public String parse(StringReader reader) {
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        return reader.getString().substring(start, reader.getCursor());
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private AliasWordArgument() {
    }
}
