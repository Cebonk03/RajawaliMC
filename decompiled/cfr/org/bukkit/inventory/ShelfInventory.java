/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.block.Shelf;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;

public interface ShelfInventory
extends Inventory {
    @Override
    @Nullable
    public Shelf getHolder();
}

