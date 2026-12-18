/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Chest;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftLootable;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import org.bukkit.inventory.Inventory;

public class CraftChest
extends CraftLootable<ChestBlockEntity>
implements Chest {
    private static transient /* synthetic */ String BCaddLpFdr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftChest(World world, ChestBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftChest(CraftChest state, Location location) {
        super(state, location);
    }

    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventory((Container)this.getSnapshot());
    }

    @Override
    public Inventory getBlockInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventory((Container)this.getBlockEntity());
    }

    @Override
    public Inventory getInventory() {
        ChestBlock chestBlock;
        CraftInventory inventory = (CraftInventory)this.getBlockInventory();
        if (!this.isPlaced() || this.isWorldGeneration()) {
            return inventory;
        }
        CraftWorld world = (CraftWorld)this.getWorld();
        Block block = this.data.getBlock();
        ChestBlock block2 = block instanceof ChestBlock ? (chestBlock = (ChestBlock)block) : (ChestBlock)Blocks.CHEST;
        MenuProvider provider = block2.getMenuProvider(this.data, world.getHandle(), this.getPosition(), true);
        if (provider instanceof ChestBlock.DoubleInventory) {
            inventory = new CraftInventoryDoubleChest((ChestBlock.DoubleInventory)provider);
        }
        return inventory;
    }

    @Override
    public void open() {
        this.requirePlaced();
        if (!((ChestBlockEntity)this.getBlockEntity()).openersCounter.opened && this.getWorldHandle() instanceof Level) {
            BlockState block = ((ChestBlockEntity)this.getBlockEntity()).getBlockState();
            int openCount = ((ChestBlockEntity)this.getBlockEntity()).openersCounter.getOpenerCount();
            ((ChestBlockEntity)this.getBlockEntity()).openersCounter.onAPIOpen((Level)this.getWorldHandle(), this.getPosition(), block);
            ((ChestBlockEntity)this.getBlockEntity()).openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, openCount + 1);
        }
        ((ChestBlockEntity)this.getBlockEntity()).openersCounter.opened = true;
    }

    @Override
    public void close() {
        this.requirePlaced();
        if (((ChestBlockEntity)this.getBlockEntity()).openersCounter.opened && this.getWorldHandle() instanceof Level) {
            BlockState block = ((ChestBlockEntity)this.getBlockEntity()).getBlockState();
            int openCount = ((ChestBlockEntity)this.getBlockEntity()).openersCounter.getOpenerCount();
            ((ChestBlockEntity)this.getBlockEntity()).openersCounter.onAPIClose((Level)this.getWorldHandle(), this.getPosition(), block);
            ((ChestBlockEntity)this.getBlockEntity()).openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, 0);
        }
        ((ChestBlockEntity)this.getBlockEntity()).openersCounter.opened = false;
    }

    @Override
    public CraftChest copy() {
        return new CraftChest(this, null);
    }

    @Override
    public CraftChest copy(Location location) {
        return new CraftChest(this, location);
    }

    @Override
    public boolean isOpen() {
        return ((ChestBlockEntity)this.getBlockEntity()).openersCounter.opened;
    }

    @Override
    public boolean isBlocked() {
        if (!this.isPlaced()) {
            return false;
        }
        LevelAccessor world = this.getWorldHandle();
        if (ChestBlock.isChestBlockedAt(world, this.getPosition())) {
            return true;
        }
        if (ChestBlock.getBlockType(this.data) == DoubleBlockCombiner.BlockType.SINGLE) {
            return false;
        }
        Direction direction = ChestBlock.getConnectedDirection(this.data);
        BlockPos neighbourBlockPos = this.getPosition().relative(direction);
        BlockState neighbourBlockState = world.getBlockStateIfLoaded(neighbourBlockPos);
        return neighbourBlockState != null && neighbourBlockState.is(this.data.getBlock()) && ChestBlock.getBlockType(neighbourBlockState) != DoubleBlockCombiner.BlockType.SINGLE && ChestBlock.getConnectedDirection(neighbourBlockState) == direction.getOpposite() && ChestBlock.isChestBlockedAt(world, neighbourBlockPos);
    }
}

