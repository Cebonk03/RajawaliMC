// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;

record PaperRemoveStatusEffects(RemoveStatusEffectsConsumeEffect internal) implements ConsumeEffect.RemoveStatusEffects, PaperConsumableEffect {
    @Override
    public RegistryKeySet<PotionEffectType> removeEffects() {
        return PaperRegistrySets.convertToApi(RegistryKey.MOB_EFFECT, this.internal.effects());
    }
}
