// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BarrelBlock;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Barrel;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;

public class CraftBarrel extends CraftLootable<BarrelBlockEntity> implements Barrel
{
    public CraftBarrel(final World world, final BarrelBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBarrel(final CraftBarrel state, final Location location) {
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
    public void open() {
        this.requirePlaced();
        if (!this.getBlockEntity().openersCounter.opened) {
            final net.minecraft.world.level.block.state.BlockState state = this.getBlockEntity().getBlockState();
            final boolean open = state.getValue((Property<Boolean>)BarrelBlock.OPEN);
            if (!open) {
                this.getBlockEntity().updateBlockState(state, true);
                if (this.getWorldHandle() instanceof Level) {
                    this.getBlockEntity().playSound(state, SoundEvents.BARREL_OPEN);
                }
            }
        }
        this.getBlockEntity().openersCounter.opened = true;
    }
    
    @Override
    public void close() {
        this.requirePlaced();
        if (this.getBlockEntity().openersCounter.opened) {
            final net.minecraft.world.level.block.state.BlockState state = this.getBlockEntity().getBlockState();
            this.getBlockEntity().updateBlockState(state, false);
            if (this.getWorldHandle() instanceof Level) {
                this.getBlockEntity().playSound(state, SoundEvents.BARREL_CLOSE);
            }
        }
        this.getBlockEntity().openersCounter.opened = false;
    }
    
    @Override
    public CraftBarrel copy() {
        return new CraftBarrel(this, null);
    }
    
    @Override
    public CraftBarrel copy(final Location location) {
        return new CraftBarrel(this, location);
    }
    
    @Override
    public boolean isOpen() {
        return this.getBlockEntity().openersCounter.opened;
    }
}
