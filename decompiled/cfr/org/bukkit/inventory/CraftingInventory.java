/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CraftingInventory
extends Inventory {
    @Nullable
    public ItemStack getResult();

    public @Nullable ItemStack @NotNull [] getMatrix();

    public void setResult(@Nullable ItemStack var1);

    public void setMatrix(@Nullable ItemStack @NotNull [] var1);

    @Nullable
    public Recipe getRecipe();
}

