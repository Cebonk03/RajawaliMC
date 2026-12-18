// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.LecternInventory;
import org.bukkit.inventory.InventoryView;

public interface LecternView extends InventoryView
{
    @NotNull
    LecternInventory getTopInventory();
    
    int getPage();
    
    void setPage(final int p0);
}
