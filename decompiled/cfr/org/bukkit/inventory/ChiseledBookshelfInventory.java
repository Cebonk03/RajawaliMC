/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.block.ChiseledBookshelf;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;

public interface ChiseledBookshelfInventory
extends Inventory {
    @Override
    @Nullable
    public ChiseledBookshelf getHolder();
}

