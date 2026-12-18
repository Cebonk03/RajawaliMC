/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import java.util.List;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.StonecutterInventory;
import org.bukkit.inventory.StonecuttingRecipe;
import org.jetbrains.annotations.NotNull;

public interface StonecutterView
extends InventoryView {
    @Override
    @NotNull
    public StonecutterInventory getTopInventory();

    public int getSelectedRecipeIndex();

    @NotNull
    public List<StonecuttingRecipe> getRecipes();

    public int getRecipeAmount();
}

