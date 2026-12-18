// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EnderChest;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;

public class CraftEnderChest extends CraftBlockEntityState<EnderChestBlockEntity> implements EnderChest
{
    public CraftEnderChest(final World world, final EnderChestBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftEnderChest(final CraftEnderChest state, final Location location) {
        super(state, location);
    }
    
    @Override
    public void open() {
        this.requirePlaced();
        if (!this.getBlockEntity().openersCounter.opened && this.getWorldHandle() instanceof Level) {
            final net.minecraft.world.level.block.state.BlockState block = this.getBlockEntity().getBlockState();
            final int openCount = this.getBlockEntity().openersCounter.getOpenerCount();
            this.getBlockEntity().openersCounter.onAPIOpen((Level)this.getWorldHandle(), this.getPosition(), block);
            this.getBlockEntity().openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, openCount + 1);
        }
        this.getBlockEntity().openersCounter.opened = true;
    }
    
    @Override
    public void close() {
        this.requirePlaced();
        if (this.getBlockEntity().openersCounter.opened && this.getWorldHandle() instanceof Level) {
            final net.minecraft.world.level.block.state.BlockState block = this.getBlockEntity().getBlockState();
            final int openCount = this.getBlockEntity().openersCounter.getOpenerCount();
            this.getBlockEntity().openersCounter.onAPIClose((Level)this.getWorldHandle(), this.getPosition(), block);
            this.getBlockEntity().openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, 0);
        }
        this.getBlockEntity().openersCounter.opened = false;
    }
    
    @Override
    public CraftEnderChest copy() {
        return new CraftEnderChest(this, null);
    }
    
    @Override
    public CraftEnderChest copy(final Location location) {
        return new CraftEnderChest(this, location);
    }
    
    @Override
    public boolean isOpen() {
        return this.getBlockEntity().openersCounter.opened;
    }
    
    @Override
    public boolean isBlocked() {
        final BlockPos abovePos = this.getPosition().above();
        return this.isPlaced() && this.getWorldHandle().getBlockState(abovePos).isRedstoneConductor(this.getWorldHandle(), abovePos);
    }
}
