/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface EnchantingInventory
extends Inventory {
    public void setItem(@Nullable ItemStack var1);

    @Nullable
    public ItemStack getItem();

    public void setSecondary(@Nullable ItemStack var1);

    @Nullable
    public ItemStack getSecondary();
}

