/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public interface ItemCraftResult {
    @NotNull
    public ItemStack getResult();

    @NotNull
    public @NotNull ItemStack @NotNull [] getResultingMatrix();

    @NotNull
    public List<ItemStack> getOverflowItems();
}

