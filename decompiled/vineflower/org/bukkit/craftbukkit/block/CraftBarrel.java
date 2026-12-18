package org.bukkit.craftbukkit.block;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Barrel;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;

public class CraftBarrel extends CraftLootable<BarrelBlockEntity> implements Barrel {
   public CraftBarrel(World world, BarrelBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftBarrel(CraftBarrel state, Location location) {
      super(state, location);
   }

   @Override
   public Inventory getSnapshotInventory() {
      return new CraftInventory(this.getSnapshot());
   }

   @Override
   public Inventory getInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventory(this.getBlockEntity());
   }

   @Override
   public void open() {
      this.requirePlaced();
      if (!this.getBlockEntity().openersCounter.opened) {
         BlockState state = this.getBlockEntity().getBlockState();
         boolean open = state.getValue(BarrelBlock.OPEN);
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
         BlockState state = this.getBlockEntity().getBlockState();
         this.getBlockEntity().updateBlockState(state, false);
         if (this.getWorldHandle() instanceof Level) {
            this.getBlockEntity().playSound(state, SoundEvents.BARREL_CLOSE);
         }
      }

      this.getBlockEntity().openersCounter.opened = false;
   }

   public CraftBarrel copy() {
      return new CraftBarrel(this, null);
   }

   public CraftBarrel copy(Location location) {
      return new CraftBarrel(this, location);
   }

   @Override
   public boolean isOpen() {
      return this.getBlockEntity().openersCounter.opened;
   }
}
