// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface CartographyInventory extends Inventory
{
    @Nullable
    default ItemStack getResult() {
        return this.getItem(2);
    }
    
    default void setResult(@Nullable final ItemStack newResult) {
        this.setItem(2, newResult);
    }
}
