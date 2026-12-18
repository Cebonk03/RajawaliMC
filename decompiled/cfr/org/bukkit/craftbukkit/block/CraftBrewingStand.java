/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BrewingStand;
import org.bukkit.craftbukkit.block.CraftContainer;
import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
import org.bukkit.inventory.BrewerInventory;

public class CraftBrewingStand
extends CraftContainer<BrewingStandBlockEntity>
implements BrewingStand {
    private static transient /* synthetic */ String ixCmuZQLHB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBrewingStand(World world, BrewingStandBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftBrewingStand(CraftBrewingStand state, Location location) {
        super(state, location);
    }

    @Override
    public BrewerInventory getSnapshotInventory() {
        return new CraftInventoryBrewer((Container)this.getSnapshot());
    }

    @Override
    public BrewerInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryBrewer((Container)this.getBlockEntity());
    }

    @Override
    public int getBrewingTime() {
        return ((BrewingStandBlockEntity)this.getSnapshot()).brewTime;
    }

    @Override
    public void setBrewingTime(int brewTime) {
        ((BrewingStandBlockEntity)this.getSnapshot()).brewTime = brewTime;
    }

    @Override
    public void setRecipeBrewTime(int recipeBrewTime) {
        Preconditions.checkArgument(recipeBrewTime > 0, "recipeBrewTime must be positive");
        ((BrewingStandBlockEntity)this.getSnapshot()).recipeBrewTime = recipeBrewTime;
    }

    @Override
    public int getRecipeBrewTime() {
        return ((BrewingStandBlockEntity)this.getSnapshot()).recipeBrewTime;
    }

    @Override
    public int getFuelLevel() {
        return ((BrewingStandBlockEntity)this.getSnapshot()).fuel;
    }

    @Override
    public void setFuelLevel(int level) {
        ((BrewingStandBlockEntity)this.getSnapshot()).fuel = level;
    }

    @Override
    public CraftBrewingStand copy() {
        return new CraftBrewingStand(this, null);
    }

    @Override
    public CraftBrewingStand copy(Location location) {
        return new CraftBrewingStand(this, location);
    }
}

