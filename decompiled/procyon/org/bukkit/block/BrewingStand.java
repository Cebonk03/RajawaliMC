// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.BrewerInventory;
import org.jetbrains.annotations.ApiStatus;

public interface BrewingStand extends Container
{
    int getBrewingTime();
    
    void setBrewingTime(final int p0);
    
    @ApiStatus.Experimental
    void setRecipeBrewTime(final int p0);
    
    @ApiStatus.Experimental
    int getRecipeBrewTime();
    
    int getFuelLevel();
    
    void setFuelLevel(final int p0);
    
    @NotNull
    BrewerInventory getInventory();
    
    @NotNull
    BrewerInventory getSnapshotInventory();
}
