// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.potion;

import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.potion.PotionMix;

public interface PotionBrewer
{
    void addPotionMix(@NotNull final PotionMix p0);
    
    void removePotionMix(@NotNull final NamespacedKey p0);
    
    void resetPotionMixes();
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @NotNull
    default PotionEffect createEffect(@NotNull final PotionEffectType potion, final int duration, final int amplifier) {
        return potion.createEffect(duration, amplifier);
    }
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    @NotNull
    default Collection<PotionEffect> getEffectsFromDamage(final int damage) {
        return new ArrayList<PotionEffect>();
    }
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    @NotNull
    Collection<PotionEffect> getEffects(@NotNull final PotionType p0, final boolean p1, final boolean p2);
}
