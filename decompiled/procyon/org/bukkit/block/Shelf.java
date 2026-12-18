// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ShelfInventory;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.block.TileStateInventoryHolder;

@NullMarked
public interface Shelf extends TileStateInventoryHolder
{
    ShelfInventory getInventory();
    
    ShelfInventory getSnapshotInventory();
}
