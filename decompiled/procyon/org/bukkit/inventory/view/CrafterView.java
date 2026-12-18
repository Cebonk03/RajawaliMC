// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.CrafterInventory;
import org.bukkit.inventory.InventoryView;

public interface CrafterView extends InventoryView
{
    @NotNull
    CrafterInventory getTopInventory();
    
    boolean isSlotDisabled(final int p0);
    
    boolean isPowered();
    
    void setSlotDisabled(final int p0, final boolean p1);
}
