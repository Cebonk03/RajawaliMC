// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import com.destroystokyo.paper.entity.RangedEntity;

public interface Witch extends Raider, RangedEntity
{
    boolean isDrinkingPotion();
    
    int getPotionUseTimeLeft();
    
    void setPotionUseTimeLeft(final int p0);
    
    @NotNull
    ItemStack getDrinkingPotion();
    
    void setDrinkingPotion(@Nullable final ItemStack p0);
}
