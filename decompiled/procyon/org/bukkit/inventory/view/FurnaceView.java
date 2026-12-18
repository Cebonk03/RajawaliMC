// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.InventoryView;

public interface FurnaceView extends InventoryView
{
    @NotNull
    FurnaceInventory getTopInventory();
    
    float getCookTime();
    
    float getBurnTime();
    
    boolean isBurning();
    
    void setCookTime(final int p0, final int p1);
    
    void setBurnTime(final int p0, final int p1);
}
