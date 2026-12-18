/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface StonecutterInventory
extends Inventory {
    @Nullable
    default public ItemStack getInputItem() {
        return this.getItem(0);
    }

    default public void setInputItem(@Nullable ItemStack itemStack) {
        this.setItem(0, itemStack);
    }

    @Nullable
    default public ItemStack getResult() {
        return this.getItem(1);
    }

    default public void setResult(@Nullable ItemStack itemStack) {
        this.setItem(1, itemStack);
    }
}

