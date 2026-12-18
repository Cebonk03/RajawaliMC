/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.block.Container;
import org.bukkit.inventory.BrewerInventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public interface BrewingStand
extends Container {
    public int getBrewingTime();

    public void setBrewingTime(int var1);

    @ApiStatus.Experimental
    public void setRecipeBrewTime(@Range(from=1L, to=0x7FFFFFFFL) int var1);

    @ApiStatus.Experimental
    public @Range(from=1L, to=0x7FFFFFFFL) int getRecipeBrewTime();

    public int getFuelLevel();

    public void setFuelLevel(int var1);

    @Override
    @NotNull
    public BrewerInventory getInventory();

    @Override
    @NotNull
    public BrewerInventory getSnapshotInventory();
}

