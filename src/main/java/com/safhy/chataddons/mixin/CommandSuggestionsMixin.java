package com.safhy.chataddons.mixin;

import com.safhy.chataddons.SuggestionAnimator;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.CommandSuggestions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {
    //? if >=26.4 {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void chataddons$beginSuggestionScroll(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else if >=26.1 {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"))
    private void chataddons$beginSuggestionScroll(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void chataddons$beginSuggestionScroll(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
    *///?}
        SuggestionAnimator.begin(graphics, (CommandSuggestions) (Object) this);
    }

    //? if >=26.4 {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void chataddons$endSuggestionScroll(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else if >=26.1 {
    /*@Inject(method = "extractRenderState", at = @At("RETURN"))
    private void chataddons$endSuggestionScroll(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("RETURN"))
    private void chataddons$endSuggestionScroll(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
    *///?}
        SuggestionAnimator.end(graphics, (CommandSuggestions) (Object) this);
    }
}
