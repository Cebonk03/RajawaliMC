// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.sounds.SoundEvent;
import net.kyori.adventure.key.Key;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;

record PaperPlaySound(PlaySoundConsumeEffect internal) implements ConsumeEffect.PlaySound, PaperConsumableEffect {
    @Override
    public Key sound() {
        return PaperAdventure.asAdventure(this.internal.sound().value().location());
    }
}
