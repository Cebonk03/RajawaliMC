/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EnderChest;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftEnderChest
extends CraftBlockEntityState<EnderChestBlockEntity>
implements EnderChest {
    private static transient /* synthetic */ String tSpHVHYgHZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftEnderChest(World world, EnderChestBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftEnderChest(CraftEnderChest state, Location location) {
        super(state, location);
    }

    @Override
    public void open() {
        this.requirePlaced();
        if (!((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.opened && this.getWorldHandle() instanceof Level) {
            BlockState block = ((EnderChestBlockEntity)this.getBlockEntity()).getBlockState();
            int openCount = ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.getOpenerCount();
            ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.onAPIOpen((Level)this.getWorldHandle(), this.getPosition(), block);
            ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, openCount + 1);
        }
        ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.opened = true;
    }

    @Override
    public void close() {
        this.requirePlaced();
        if (((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.opened && this.getWorldHandle() instanceof Level) {
            BlockState block = ((EnderChestBlockEntity)this.getBlockEntity()).getBlockState();
            int openCount = ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.getOpenerCount();
            ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.onAPIClose((Level)this.getWorldHandle(), this.getPosition(), block);
            ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, 0);
        }
        ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.opened = false;
    }

    @Override
    public CraftEnderChest copy() {
        return new CraftEnderChest(this, null);
    }

    @Override
    public CraftEnderChest copy(Location location) {
        return new CraftEnderChest(this, location);
    }

    @Override
    public boolean isOpen() {
        return ((EnderChestBlockEntity)this.getBlockEntity()).openersCounter.opened;
    }

    @Override
    public boolean isBlocked() {
        BlockPos abovePos = this.getPosition().above();
        return this.isPlaced() && this.getWorldHandle().getBlockState(abovePos).isRedstoneConductor(this.getWorldHandle(), abovePos);
    }
}

