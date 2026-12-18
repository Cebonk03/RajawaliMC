// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.Block;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Chest;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public class CraftChest extends CraftLootable<ChestBlockEntity> implements Chest
{
    public CraftChest(final World world, final ChestBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftChest(final CraftChest state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getSnapshot());
    }
    
    @Override
    public Inventory getBlockInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getBlockEntity());
    }
    
    @Override
    public Inventory getInventory() {
        CraftInventory inventory = (CraftInventory)this.getBlockInventory();
        if (!this.isPlaced() || this.isWorldGeneration()) {
            return inventory;
        }
        final CraftWorld world = (CraftWorld)this.getWorld();
        final Block block2 = super.data.getBlock();
        ChestBlock chestBlock2;
        if (block2 instanceof final ChestBlock chestBlock3) {
            final ChestBlock chestBlock = chestBlock2 = chestBlock3;
        }
        else {
            chestBlock2 = (ChestBlock)Blocks.CHEST;
        }
        final ChestBlock block = chestBlock2;
        final MenuProvider provider = block.getMenuProvider(super.data, world.getHandle(), this.getPosition(), true);
        if (provider instanceof final ChestBlock.DoubleInventory doubleInventory) {
            inventory = new CraftInventoryDoubleChest(doubleInventory);
        }
        return inventory;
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
    public CraftChest copy() {
        return new CraftChest(this, null);
    }
    
    @Override
    public CraftChest copy(final Location location) {
        return new CraftChest(this, location);
    }
    
    @Override
    public boolean isOpen() {
        return this.getBlockEntity().openersCounter.opened;
    }
    
    @Override
    public boolean isBlocked() {
        if (!this.isPlaced()) {
            return false;
        }
        final LevelAccessor world = this.getWorldHandle();
        if (ChestBlock.isChestBlockedAt(world, this.getPosition())) {
            return true;
        }
        if (ChestBlock.getBlockType(super.data) == DoubleBlockCombiner.BlockType.SINGLE) {
            return false;
        }
        final Direction direction = ChestBlock.getConnectedDirection(super.data);
        final BlockPos neighbourBlockPos = this.getPosition().relative(direction);
        final net.minecraft.world.level.block.state.BlockState neighbourBlockState = world.getBlockStateIfLoaded(neighbourBlockPos);
        return neighbourBlockState != null && neighbourBlockState.is(super.data.getBlock()) && ChestBlock.getBlockType(neighbourBlockState) != DoubleBlockCombiner.BlockType.SINGLE && ChestBlock.getConnectedDirection(neighbourBlockState) == direction.getOpposite() && ChestBlock.isChestBlockedAt(world, neighbourBlockPos);
    }
}
