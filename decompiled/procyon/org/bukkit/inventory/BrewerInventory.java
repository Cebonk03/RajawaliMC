// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.block.BrewingStand;
import org.jetbrains.annotations.Nullable;

public interface BrewerInventory extends Inventory
{
    @Nullable
    ItemStack getIngredient();
    
    void setIngredient(@Nullable final ItemStack p0);
    
    @Nullable
    ItemStack getFuel();
    
    void setFuel(@Nullable final ItemStack p0);
    
    @Nullable
    BrewingStand getHolder();
}
