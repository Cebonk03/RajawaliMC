/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.block.TileStateInventoryHolder;
import org.bukkit.inventory.ShelfInventory;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Shelf
extends TileStateInventoryHolder {
    @Override
    public ShelfInventory getInventory();

    @Override
    public ShelfInventory getSnapshotInventory();
}

