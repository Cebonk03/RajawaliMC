// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;
import org.bukkit.block.Shelf;

public interface ShelfInventory extends Inventory
{
    @Nullable
    Shelf getHolder();
}
