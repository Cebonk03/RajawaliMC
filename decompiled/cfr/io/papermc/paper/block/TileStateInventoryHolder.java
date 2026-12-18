/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block;

import org.bukkit.block.TileState;
import org.bukkit.inventory.BlockInventoryHolder;
import org.bukkit.inventory.Inventory;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface TileStateInventoryHolder
extends TileState,
BlockInventoryHolder {
    @Override
    public Inventory getInventory();

    public Inventory getSnapshotInventory();
}

