// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.bukkit.DyeColor;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.ShulkerBox;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public class CraftShulkerBox extends CraftLootable<ShulkerBoxBlockEntity> implements ShulkerBox
{
    public CraftShulkerBox(final World world, final ShulkerBoxBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftShulkerBox(final CraftShulkerBox state, final Location location) {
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
    public DyeColor getColor() {
        final net.minecraft.world.item.DyeColor color = ((ShulkerBoxBlock)CraftBlockType.bukkitToMinecraft(this.getType())).color;
        return (color == null) ? null : DyeColor.getByWoolData((byte)color.getId());
    }
    
    @Override
    public void open() {
        this.requirePlaced();
        if (!this.getBlockEntity().opened && this.getWorldHandle() instanceof Level) {
            final Level world = this.getBlockEntity().getLevel();
            world.blockEvent(this.getPosition(), this.getBlockEntity().getBlockState().getBlock(), 1, 1);
            world.playSound(null, this.getPosition(), SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS, 0.5f, world.random.nextFloat() * 0.1f + 0.9f);
        }
        this.getBlockEntity().opened = true;
    }
    
    @Override
    public void close() {
        this.requirePlaced();
        if (this.getBlockEntity().opened && this.getWorldHandle() instanceof Level) {
            final Level world = this.getBlockEntity().getLevel();
            world.blockEvent(this.getPosition(), this.getBlockEntity().getBlockState().getBlock(), 1, 0);
            world.playSound(null, this.getPosition(), SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS, 0.5f, world.random.nextFloat() * 0.1f + 0.9f);
        }
        this.getBlockEntity().opened = false;
    }
    
    @Override
    public CraftShulkerBox copy() {
        return new CraftShulkerBox(this, null);
    }
    
    @Override
    public CraftShulkerBox copy(final Location location) {
        return new CraftShulkerBox(this, location);
    }
    
    @Override
    public boolean isOpen() {
        return this.getBlockEntity().opened;
    }
}
