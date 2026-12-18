/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface CartographyInventory
extends Inventory {
    @Nullable
    default public ItemStack getResult() {
        return this.getItem(2);
    }

    default public void setResult(@Nullable ItemStack newResult) {
        this.setItem(2, newResult);
    }
}

