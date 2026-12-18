/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.block.TileStateInventoryHolder;
import org.bukkit.inventory.ChiseledBookshelfInventory;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public interface ChiseledBookshelf
extends TileStateInventoryHolder {
    public int getLastInteractedSlot();

    public void setLastInteractedSlot(int var1);

    @Override
    @NotNull
    public ChiseledBookshelfInventory getInventory();

    @Override
    @NotNull
    public ChiseledBookshelfInventory getSnapshotInventory();

    public int getSlot(@NotNull Vector var1);
}

