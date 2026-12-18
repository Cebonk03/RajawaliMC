/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.block.DecoratedPot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface DecoratedPotInventory
extends Inventory {
    public void setItem(@Nullable ItemStack var1);

    @Nullable
    public ItemStack getItem();

    @Override
    @Nullable
    public DecoratedPot getHolder();
}

