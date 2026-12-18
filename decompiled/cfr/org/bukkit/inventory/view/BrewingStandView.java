/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public interface BrewingStandView
extends InventoryView {
    @Override
    @NotNull
    public BrewerInventory getTopInventory();

    public int getFuelLevel();

    public int getBrewingTicks();

    public void setFuelLevel(int var1) throws IllegalArgumentException;

    public void setBrewingTicks(int var1) throws IllegalArgumentException;

    @ApiStatus.Experimental
    public void setRecipeBrewTime(@Range(from=1L, to=0x7FFFFFFFL) int var1);

    @ApiStatus.Experimental
    public @Range(from=1L, to=0x7FFFFFFFL) int getRecipeBrewTime();
}

