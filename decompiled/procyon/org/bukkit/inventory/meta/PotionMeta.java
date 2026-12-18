// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.bukkit.Color;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.potion.PotionEffect;
import java.util.List;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Nullable;
import org.bukkit.potion.PotionData;

public interface PotionMeta extends ItemMeta
{
    @Deprecated(since = "1.20.6", forRemoval = true)
    void setBasePotionData(@Nullable final PotionData p0);
    
    @Deprecated(since = "1.20.6", forRemoval = true)
    @Nullable
    PotionData getBasePotionData();
    
    void setBasePotionType(@Nullable final PotionType p0);
    
    @Nullable
    PotionType getBasePotionType();
    
    boolean hasBasePotionType();
    
    boolean hasCustomEffects();
    
    @NotNull
    List<PotionEffect> getCustomEffects();
    
    @NotNull
    List<PotionEffect> getAllEffects();
    
    boolean addCustomEffect(@NotNull final PotionEffect p0, final boolean p1);
    
    boolean removeCustomEffect(@NotNull final PotionEffectType p0);
    
    boolean hasCustomEffect(@NotNull final PotionEffectType p0);
    
    @Deprecated(since = "1.9")
    boolean setMainEffect(@NotNull final PotionEffectType p0);
    
    boolean clearCustomEffects();
    
    boolean hasColor();
    
    @Nullable
    Color getColor();
    
    void setColor(@Nullable final Color p0);
    
    @NotNull
    Color computeEffectiveColor();
    
    @Deprecated(forRemoval = true, since = "1.21.4")
    default boolean hasCustomName() {
        return this.hasCustomPotionName();
    }
    
    @Deprecated(forRemoval = true, since = "1.21.4")
    @Nullable
    default String getCustomName() {
        return this.getCustomPotionName();
    }
    
    @Deprecated(forRemoval = true, since = "1.21.4")
    default void setCustomName(@Nullable final String name) {
        this.setCustomPotionName(name);
    }
    
    boolean hasCustomPotionName();
    
    @Nullable
    String getCustomPotionName();
    
    void setCustomPotionName(@Nullable final String p0);
    
    PotionMeta clone();
}
