// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ChiseledBookshelfInventory;
import io.papermc.paper.block.TileStateInventoryHolder;

public interface ChiseledBookshelf extends TileStateInventoryHolder
{
    int getLastInteractedSlot();
    
    void setLastInteractedSlot(final int p0);
    
    @NotNull
    ChiseledBookshelfInventory getInventory();
    
    @NotNull
    ChiseledBookshelfInventory getSnapshotInventory();
    
    int getSlot(@NotNull final Vector p0);
}
