// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Nullable;
import org.bukkit.potion.PotionData;

public interface Arrow extends AbstractArrow
{
    @Deprecated(since = "1.20.6", forRemoval = true)
    void setBasePotionData(@Nullable final PotionData p0);
    
    @Deprecated(since = "1.20.6", forRemoval = true)
    @Nullable
    PotionData getBasePotionData();
    
    void setBasePotionType(@Nullable final PotionType p0);
    
    @Nullable
    PotionType getBasePotionType();
    
    @Nullable
    Color getColor();
    
    void setColor(@Nullable final Color p0);
    
    boolean hasCustomEffects();
    
    @NotNull
    List<PotionEffect> getCustomEffects();
    
    boolean addCustomEffect(@NotNull final PotionEffect p0, final boolean p1);
    
    boolean removeCustomEffect(@NotNull final PotionEffectType p0);
    
    boolean hasCustomEffect(@Nullable final PotionEffectType p0);
    
    void clearCustomEffects();
}
