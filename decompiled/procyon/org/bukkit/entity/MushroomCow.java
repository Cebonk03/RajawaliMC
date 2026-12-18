// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Contract;
import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import org.jetbrains.annotations.NotNull;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import io.papermc.paper.entity.Shearable;

public interface MushroomCow extends AbstractCow, Shearable
{
    boolean hasEffectsForNextStew();
    
    @NotNull
    List<PotionEffect> getEffectsForNextStew();
    
    @Deprecated(forRemoval = true, since = "1.20.2")
    boolean addEffectToNextStew(@NotNull final PotionEffect p0, final boolean p1);
    
    boolean addEffectToNextStew(@NotNull final SuspiciousEffectEntry p0, final boolean p1);
    
    boolean removeEffectFromNextStew(@NotNull final PotionEffectType p0);
    
    boolean hasEffectForNextStew(@NotNull final PotionEffectType p0);
    
    void clearEffectsForNextStew();
    
    @NotNull
    Variant getVariant();
    
    void setVariant(@NotNull final Variant p0);
    
    @Deprecated(forRemoval = true, since = "1.20.2")
    @Contract("-> fail")
    default int getStewEffectDuration() {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #getStewEffects");
    }
    
    @Deprecated(forRemoval = true, since = "1.20.2")
    @Contract("_ -> fail")
    default void setStewEffectDuration(final int duration) {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #setStewEffects");
    }
    
    @Deprecated(forRemoval = true, since = "1.20.2")
    @Contract("-> fail")
    default PotionEffectType getStewEffectType() {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #getStewEffects");
    }
    
    @Deprecated(forRemoval = true, since = "1.20.2")
    @Contract("_ -> fail")
    default void setStewEffect(@Nullable final PotionEffectType type) {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #setStewEffects");
    }
    
    List<SuspiciousEffectEntry> getStewEffects();
    
    void setStewEffects(final List<SuspiciousEffectEntry> p0);
    
    public enum Variant
    {
        RED, 
        BROWN;
    }
}
