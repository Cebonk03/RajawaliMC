// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.bukkit.entity.TropicalFish;
import org.jetbrains.annotations.NotNull;
import org.bukkit.DyeColor;

public interface TropicalFishBucketMeta extends ItemMeta
{
    @NotNull
    DyeColor getPatternColor();
    
    void setPatternColor(@NotNull final DyeColor p0);
    
    @NotNull
    DyeColor getBodyColor();
    
    void setBodyColor(@NotNull final DyeColor p0);
    
    @NotNull
    TropicalFish.Pattern getPattern();
    
    void setPattern(@NotNull final TropicalFish.Pattern p0);
    
    boolean hasVariant();
    
    @NotNull
    TropicalFishBucketMeta clone();
}
