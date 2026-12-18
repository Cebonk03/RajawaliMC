package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Chest;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import org.bukkit.inventory.Inventory;

public class CraftChest extends CraftLootable<ChestBlockEntity> implements Chest {
   public CraftChest(World world, ChestBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftChest(CraftChest state, Location location) {
      super(state, location);
   }

   @Override
   public Inventory getSnapshotInventory() {
      return new CraftInventory(this.getSnapshot());
   }

   @Override
   public Inventory getBlockInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventory(this.getBlockEntity());
   }

   @Override
   public Inventory getInventory() {
      CraftInventory inventory = (CraftInventory)this.getBlockInventory();
      if (this.isPlaced() && !this.isWorldGeneration()) {
         CraftWorld world = (CraftWorld)this.getWorld();
         ChestBlock block = super.data.getBlock() instanceof ChestBlock chestBlock ? chestBlock : (ChestBlock)Blocks.CHEST;
         MenuProvider provider = block.getMenuProvider(super.data, world.getHandle(), this.getPosition(), true);
         if (provider instanceof ChestBlock.DoubleInventory) {
            inventory = new CraftInventoryDoubleChest((ChestBlock.DoubleInventory)provider);
         }

         return inventory;
      } else {
         return inventory;
      }
   }

   @Override
   public void open() {
      this.requirePlaced();
      if (!this.getBlockEntity().openersCounter.opened && this.getWorldHandle() instanceof Level) {
         BlockState block = this.getBlockEntity().getBlockState();
         int openCount = this.getBlockEntity().openersCounter.getOpenerCount();
         this.getBlockEntity().openersCounter.onAPIOpen((Level)this.getWorldHandle(), this.getPosition(), block);
         this.getBlockEntity().openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, openCount + 1);
      }

      this.getBlockEntity().openersCounter.opened = true;
   }

   @Override
   public void close() {
      this.requirePlaced();
      if (this.getBlockEntity().openersCounter.opened && this.getWorldHandle() instanceof Level) {
         BlockState block = this.getBlockEntity().getBlockState();
         int openCount = this.getBlockEntity().openersCounter.getOpenerCount();
         this.getBlockEntity().openersCounter.onAPIClose((Level)this.getWorldHandle(), this.getPosition(), block);
         this.getBlockEntity().openersCounter.openerAPICountChanged((Level)this.getWorldHandle(), this.getPosition(), block, openCount, 0);
      }

      this.getBlockEntity().openersCounter.opened = false;
   }

   public CraftChest copy() {
      return new CraftChest(this, null);
   }

   public CraftChest copy(Location location) {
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

      LevelAccessor world = this.getWorldHandle();
      if (ChestBlock.isChestBlockedAt(world, this.getPosition())) {
         return true;
      }

      if (ChestBlock.getBlockType(super.data) == DoubleBlockCombiner.BlockType.SINGLE) {
         return false;
      }

      Direction direction = ChestBlock.getConnectedDirection(super.data);
      BlockPos neighbourBlockPos = this.getPosition().relative(direction);
      BlockState neighbourBlockState = world.getBlockStateIfLoaded(neighbourBlockPos);
      return neighbourBlockState != null
         && neighbourBlockState.is(super.data.getBlock())
         && ChestBlock.getBlockType(neighbourBlockState) != DoubleBlockCombiner.BlockType.SINGLE
         && ChestBlock.getConnectedDirection(neighbourBlockState) == direction.getOpposite()
         && ChestBlock.isChestBlockedAt(world, neighbourBlockPos);
   }
}
