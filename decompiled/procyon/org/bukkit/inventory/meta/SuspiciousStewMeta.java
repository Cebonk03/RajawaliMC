// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.bukkit.potion.PotionEffectType;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import org.jetbrains.annotations.NotNull;
import org.bukkit.potion.PotionEffect;
import java.util.List;

public interface SuspiciousStewMeta extends ItemMeta
{
    boolean hasCustomEffects();
    
    @NotNull
    List<PotionEffect> getCustomEffects();
    
    @Deprecated
    boolean addCustomEffect(@NotNull final PotionEffect p0, final boolean p1);
    
    boolean addCustomEffect(@NotNull final SuspiciousEffectEntry p0, final boolean p1);
    
    boolean removeCustomEffect(@NotNull final PotionEffectType p0);
    
    boolean hasCustomEffect(@NotNull final PotionEffectType p0);
    
    boolean clearCustomEffects();
    
    SuspiciousStewMeta clone();
}
