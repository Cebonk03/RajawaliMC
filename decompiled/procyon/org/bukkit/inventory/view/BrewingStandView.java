// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.InventoryView;

public interface BrewingStandView extends InventoryView
{
    @NotNull
    BrewerInventory getTopInventory();
    
    int getFuelLevel();
    
    int getBrewingTicks();
    
    void setFuelLevel(final int p0) throws IllegalArgumentException;
    
    void setBrewingTicks(final int p0) throws IllegalArgumentException;
    
    @ApiStatus.Experimental
    void setRecipeBrewTime(final int p0);
    
    @ApiStatus.Experimental
    int getRecipeBrewTime();
}
