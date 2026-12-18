// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.potion;

import org.jetbrains.annotations.Contract;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface SuspiciousEffectEntry permits SuspiciousEffectEntryImpl
{
    PotionEffectType effect();
    
    int duration();
    
    @Contract(value = "_, _ -> new", pure = true)
    default SuspiciousEffectEntry create(final PotionEffectType effectType, final int duration) {
        return new SuspiciousEffectEntryImpl(effectType, duration);
    }
}
