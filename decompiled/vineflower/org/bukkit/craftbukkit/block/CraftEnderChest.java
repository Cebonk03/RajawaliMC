package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EnderChest;

public class CraftEnderChest extends CraftBlockEntityState<EnderChestBlockEntity> implements EnderChest {
   public CraftEnderChest(World world, EnderChestBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftEnderChest(CraftEnderChest state, Location location) {
      super(state, location);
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

   public CraftEnderChest copy() {
      return new CraftEnderChest(this, null);
   }

   public CraftEnderChest copy(Location location) {
      return new CraftEnderChest(this, location);
   }

   @Override
   public boolean isOpen() {
      return this.getBlockEntity().openersCounter.opened;
   }

   @Override
   public boolean isBlocked() {
      BlockPos abovePos = this.getPosition().above();
      return this.isPlaced() && this.getWorldHandle().getBlockState(abovePos).isRedstoneConductor(this.getWorldHandle(), abovePos);
   }
}
