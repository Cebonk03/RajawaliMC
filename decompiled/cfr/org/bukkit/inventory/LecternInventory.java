/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.block.Lectern;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface LecternInventory
extends Inventory {
    @Override
    @Nullable
    public Lectern getHolder();

    @Nullable
    default public ItemStack getBook() {
        return this.getItem(0);
    }

    default public void setBook(@Nullable ItemStack book) {
        this.setItem(0, book);
    }
}

