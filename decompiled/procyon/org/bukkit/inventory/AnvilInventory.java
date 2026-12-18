// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface AnvilInventory extends Inventory
{
    @Deprecated(forRemoval = true, since = "1.21")
    @Nullable
    String getRenameText();
    
    @Deprecated(forRemoval = true, since = "1.21")
    int getRepairCostAmount();
    
    @Deprecated(forRemoval = true, since = "1.21")
    void setRepairCostAmount(final int p0);
    
    @Deprecated(forRemoval = true, since = "1.21")
    int getRepairCost();
    
    @Deprecated(forRemoval = true, since = "1.21")
    void setRepairCost(final int p0);
    
    @Deprecated(forRemoval = true, since = "1.21")
    int getMaximumRepairCost();
    
    @Deprecated(forRemoval = true, since = "1.21")
    void setMaximumRepairCost(final int p0);
    
    @Nullable
    default ItemStack getFirstItem() {
        return this.getItem(0);
    }
    
    default void setFirstItem(@Nullable final ItemStack firstItem) {
        this.setItem(0, firstItem);
    }
    
    @Nullable
    default ItemStack getSecondItem() {
        return this.getItem(1);
    }
    
    default void setSecondItem(@Nullable final ItemStack secondItem) {
        this.setItem(1, secondItem);
    }
    
    @Nullable
    default ItemStack getResult() {
        return this.getItem(2);
    }
    
    default void setResult(@Nullable final ItemStack result) {
        this.setItem(2, result);
    }
}
