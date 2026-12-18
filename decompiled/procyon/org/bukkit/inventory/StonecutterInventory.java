// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface StonecutterInventory extends Inventory
{
    @Nullable
    default ItemStack getInputItem() {
        return this.getItem(0);
    }
    
    default void setInputItem(@Nullable final ItemStack itemStack) {
        this.setItem(0, itemStack);
    }
    
    @Nullable
    default ItemStack getResult() {
        return this.getItem(1);
    }
    
    default void setResult(@Nullable final ItemStack itemStack) {
        this.setItem(1, itemStack);
    }
}
