// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block;

import org.bukkit.inventory.Inventory;
import org.jspecify.annotations.NullMarked;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.block.TileState;

@NullMarked
public interface TileStateInventoryHolder extends TileState, BlockInventoryHolder
{
    Inventory getInventory();
    
    Inventory getSnapshotInventory();
}
