// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
import net.minecraft.world.Container;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BrewingStand;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

public class CraftBrewingStand extends CraftContainer<BrewingStandBlockEntity> implements BrewingStand
{
    public CraftBrewingStand(final World world, final BrewingStandBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBrewingStand(final CraftBrewingStand state, final Location location) {
        super(state, location);
    }
    
    @Override
    public BrewerInventory getSnapshotInventory() {
        return new CraftInventoryBrewer(((CraftBlockEntityState<net.minecraft.world.Container>)this).getSnapshot());
    }
    
    @Override
    public BrewerInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryBrewer(((CraftBlockEntityState<net.minecraft.world.Container>)this).getBlockEntity());
    }
    
    @Override
    public int getBrewingTime() {
        return this.getSnapshot().brewTime;
    }
    
    @Override
    public void setBrewingTime(final int brewTime) {
        this.getSnapshot().brewTime = brewTime;
    }
    
    @Override
    public void setRecipeBrewTime(final int recipeBrewTime) {
        Preconditions.checkArgument(recipeBrewTime > 0, (Object)"recipeBrewTime must be positive");
        this.getSnapshot().recipeBrewTime = recipeBrewTime;
    }
    
    @Override
    public int getRecipeBrewTime() {
        return this.getSnapshot().recipeBrewTime;
    }
    
    @Override
    public int getFuelLevel() {
        return this.getSnapshot().fuel;
    }
    
    @Override
    public void setFuelLevel(final int level) {
        this.getSnapshot().fuel = level;
    }
    
    @Override
    public CraftBrewingStand copy() {
        return new CraftBrewingStand(this, null);
    }
    
    @Override
    public CraftBrewingStand copy(final Location location) {
        return new CraftBrewingStand(this, location);
    }
}
