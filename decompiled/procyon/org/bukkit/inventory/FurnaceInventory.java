// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.block.Furnace;
import org.jetbrains.annotations.Nullable;

public interface FurnaceInventory extends Inventory
{
    @Nullable
    ItemStack getResult();
    
    @Nullable
    ItemStack getFuel();
    
    @Nullable
    ItemStack getSmelting();
    
    void setFuel(@Nullable final ItemStack p0);
    
    void setResult(@Nullable final ItemStack p0);
    
    void setSmelting(@Nullable final ItemStack p0);
    
    boolean isFuel(@Nullable final ItemStack p0);
    
    boolean canSmelt(@Nullable final ItemStack p0);
    
    @Nullable
    Furnace getHolder();
}
