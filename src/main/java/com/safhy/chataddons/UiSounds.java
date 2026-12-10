package com.safhy.chataddons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
//? if >=26.4 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.sounds.SoundEvents;

public final class UiSounds {
    public static void click(Minecraft minecraft) {
        //? if >=26.4 {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        //?} else {
        /*minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        *///?}
    }

    public static void ping(Minecraft minecraft) {
        //? if >=26.4 {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP)));
        //?} else {
        /*minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0f));
        *///?}
    }

    private UiSounds() {
    }
}
