// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import com.google.common.base.Preconditions;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.BrewingStandView;
import org.bukkit.inventory.BrewerInventory;
import net.minecraft.world.inventory.BrewingStandMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftBrewingStandView extends CraftInventoryView<BrewingStandMenu, BrewerInventory> implements BrewingStandView
{
    public CraftBrewingStandView(final HumanEntity player, final BrewerInventory viewing, final BrewingStandMenu container) {
        super(player, viewing, container);
    }
    
    @Override
    public int getFuelLevel() {
        return ((BrewingStandMenu)super.container).getFuel();
    }
    
    @Override
    public int getBrewingTicks() {
        return ((BrewingStandMenu)super.container).getBrewingTicks();
    }
    
    @Override
    public void setFuelLevel(final int fuelLevel) {
        Preconditions.checkArgument(fuelLevel > 0, (Object)"The given fuel level must be greater than 0");
        ((T)super.container).setData(1, fuelLevel);
    }
    
    @Override
    public void setBrewingTicks(final int brewingTicks) {
        Preconditions.checkArgument(brewingTicks > 0, (Object)"The given brewing ticks must be greater than 0");
        ((T)super.container).setData(0, brewingTicks);
    }
    
    @Override
    public void setRecipeBrewTime(final int recipeBrewTime) {
        Preconditions.checkArgument(recipeBrewTime > 0, (Object)"recipeBrewTime must be positive");
        ((BrewingStandMenu)super.container).brewingStandData.set(2, recipeBrewTime);
    }
    
    @Override
    public int getRecipeBrewTime() {
        return ((BrewingStandMenu)super.container).brewingStandData.get(2);
    }
}
