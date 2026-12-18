/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface GrindstoneInventory
extends Inventory {
    @Nullable
    default public ItemStack getUpperItem() {
        return this.getItem(0);
    }

    default public void setUpperItem(@Nullable ItemStack upperItem) {
        this.setItem(0, upperItem);
    }

    @Nullable
    default public ItemStack getLowerItem() {
        return this.getItem(1);
    }

    default public void setLowerItem(@Nullable ItemStack lowerItem) {
        this.setItem(1, lowerItem);
    }

    @Nullable
    default public ItemStack getResult() {
        return this.getItem(2);
    }

    default public void setResult(@Nullable ItemStack result) {
        this.setItem(2, result);
    }
}

