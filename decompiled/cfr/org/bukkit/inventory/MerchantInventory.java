/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface MerchantInventory
extends Inventory {
    public int getSelectedRecipeIndex();

    @Nullable
    public MerchantRecipe getSelectedRecipe();

    @NotNull
    public Merchant getMerchant();
}

