// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Campfire;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;

public class CraftCampfire extends CraftBlockEntityState<CampfireBlockEntity> implements Campfire
{
    public CraftCampfire(final World world, final CampfireBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCampfire(final CraftCampfire state, final Location location) {
        super(state, location);
    }
    
    @Override
    public int getSize() {
        return this.getSnapshot().getItems().size();
    }
    
    @Override
    public ItemStack getItem(final int index) {
        final net.minecraft.world.item.ItemStack item = this.getSnapshot().getItems().get(index);
        return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
    }
    
    @Override
    public void setItem(final int index, final ItemStack item) {
        this.getSnapshot().getItems().set(index, CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public int getCookTime(final int index) {
        return this.getSnapshot().cookingProgress[index];
    }
    
    @Override
    public void setCookTime(final int index, final int cookTime) {
        this.getSnapshot().cookingProgress[index] = cookTime;
    }
    
    @Override
    public int getCookTimeTotal(final int index) {
        return this.getSnapshot().cookingTime[index];
    }
    
    @Override
    public void setCookTimeTotal(final int index, final int cookTimeTotal) {
        this.getSnapshot().cookingTime[index] = cookTimeTotal;
    }
    
    @Override
    public CraftCampfire copy() {
        return new CraftCampfire(this, null);
    }
    
    @Override
    public CraftCampfire copy(final Location location) {
        return new CraftCampfire(this, location);
    }
    
    @Override
    public void stopCooking() {
        for (int i = 0; i < this.getSnapshot().stopCooking.length; ++i) {
            this.stopCooking(i);
        }
    }
    
    @Override
    public void startCooking() {
        for (int i = 0; i < this.getSnapshot().stopCooking.length; ++i) {
            this.startCooking(i);
        }
    }
    
    @Override
    public boolean stopCooking(final int index) {
        Preconditions.checkArgument(-1 < index && index < 4, (Object)"Slot index must be between 0 (incl) to 3 (incl)");
        final boolean previous = this.isCookingDisabled(index);
        this.getSnapshot().stopCooking[index] = true;
        return previous;
    }
    
    @Override
    public boolean startCooking(final int index) {
        Preconditions.checkArgument(-1 < index && index < 4, (Object)"Slot index must be between 0 (incl) to 3 (incl)");
        final boolean previous = this.isCookingDisabled(index);
        this.getSnapshot().stopCooking[index] = false;
        return previous;
    }
    
    @Override
    public boolean isCookingDisabled(final int index) {
        Preconditions.checkArgument(-1 < index && index < 4, (Object)"Slot index must be between 0 (incl) to 3 (incl)");
        return this.getSnapshot().stopCooking[index];
    }
}
