/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.Lootable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface BrushableBlock
extends Lootable,
TileState {
    @NotNull
    public ItemStack getItem();

    public void setItem(@Nullable ItemStack var1);
}

