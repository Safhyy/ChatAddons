package com.safhy.chataddons.mixin;

import net.minecraft.client.gui.components.CommandSuggestions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CommandSuggestions.class)
public interface CommandSuggestionsAccessor {
    @Accessor("suggestions")
    CommandSuggestions.SuggestionsList chataddons$getSuggestions();

    @Accessor("suggestionLineLimit")
    int chataddons$getLineLimit();

    @Mutable
    @Accessor("suggestionLineLimit")
    void chataddons$setLineLimit(int limit);
}
