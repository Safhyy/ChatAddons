package com.safhy.chataddons.mixin;

import com.mojang.brigadier.suggestion.Suggestion;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(CommandSuggestions.SuggestionsList.class)
public interface SuggestionsListAccessor {
    @Accessor("offset")
    int chataddons$getOffset();

    @Accessor("offset")
    void chataddons$setOffset(int offset);

    @Accessor("rect")
    Rect2i chataddons$getRect();

    @Accessor("suggestionList")
    List<Suggestion> chataddons$getSuggestionList();
}
