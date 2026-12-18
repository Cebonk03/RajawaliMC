/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import com.google.common.base.Preconditions;
import net.minecraft.world.inventory.BrewingStandMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.view.BrewingStandView;

public class CraftBrewingStandView
extends CraftInventoryView<BrewingStandMenu, BrewerInventory>
implements BrewingStandView {
    private static transient /* synthetic */ String ICjYnxvzTQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBrewingStandView(HumanEntity player, BrewerInventory viewing, BrewingStandMenu container) {
        super(player, viewing, container);
    }

    @Override
    public int getFuelLevel() {
        return ((BrewingStandMenu)this.container).getFuel();
    }

    @Override
    public int getBrewingTicks() {
        return ((BrewingStandMenu)this.container).getBrewingTicks();
    }

    @Override
    public void setFuelLevel(int fuelLevel) {
        Preconditions.checkArgument(fuelLevel > 0, "The given fuel level must be greater than 0");
        ((BrewingStandMenu)this.container).setData(1, fuelLevel);
    }

    @Override
    public void setBrewingTicks(int brewingTicks) {
        Preconditions.checkArgument(brewingTicks > 0, "The given brewing ticks must be greater than 0");
        ((BrewingStandMenu)this.container).setData(0, brewingTicks);
    }

    @Override
    public void setRecipeBrewTime(int recipeBrewTime) {
        Preconditions.checkArgument(recipeBrewTime > 0, "recipeBrewTime must be positive");
        ((BrewingStandMenu)this.container).brewingStandData.set(2, recipeBrewTime);
    }

    @Override
    public int getRecipeBrewTime() {
        return ((BrewingStandMenu)this.container).brewingStandData.get(2);
    }
}

