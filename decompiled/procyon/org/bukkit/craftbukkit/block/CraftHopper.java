// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

public class CraftHopper extends CraftLootable<HopperBlockEntity> implements Hopper
{
    public CraftHopper(final World world, final HopperBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftHopper(final CraftHopper state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getSnapshot());
    }
    
    @Override
    public Inventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getBlockEntity());
    }
    
    @Override
    public CraftHopper copy() {
        return new CraftHopper(this, null);
    }
    
    @Override
    public CraftHopper copy(final Location location) {
        return new CraftHopper(this, location);
    }
    
    @Override
    public void setTransferCooldown(final int cooldown) {
        Preconditions.checkArgument(cooldown >= 0, "Hooper transfer cooldown cannot be negative (" + cooldown);
        this.getSnapshot().setCooldown(cooldown);
    }
    
    @Override
    public int getTransferCooldown() {
        return this.getSnapshot().cooldownTime;
    }
}
