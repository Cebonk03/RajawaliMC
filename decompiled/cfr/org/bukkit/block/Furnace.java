/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Container;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.FurnaceInventory;
import org.jetbrains.annotations.NotNull;

public interface Furnace
extends Container {
    public short getBurnTime();

    public void setBurnTime(short var1);

    public short getCookTime();

    public void setCookTime(short var1);

    public int getCookTimeTotal();

    public void setCookTimeTotal(int var1);

    @NotNull
    public Map<CookingRecipe<?>, Integer> getRecipesUsed();

    public double getCookSpeedMultiplier();

    public void setCookSpeedMultiplier(double var1);

    public int getRecipeUsedCount(@NotNull NamespacedKey var1);

    public boolean hasRecipeUsedCount(@NotNull NamespacedKey var1);

    public void setRecipeUsedCount(@NotNull CookingRecipe<?> var1, int var2);

    public void setRecipesUsed(@NotNull Map<CookingRecipe<?>, Integer> var1);

    @Override
    @NotNull
    public FurnaceInventory getInventory();

    @Override
    @NotNull
    public FurnaceInventory getSnapshotInventory();
}

