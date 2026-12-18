// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;
import org.bukkit.block.Lectern;

public interface LecternInventory extends Inventory
{
    @Nullable
    Lectern getHolder();
    
    @Nullable
    default ItemStack getBook() {
        return this.getItem(0);
    }
    
    default void setBook(@Nullable final ItemStack book) {
        this.setItem(0, book);
    }
}
