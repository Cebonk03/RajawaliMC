package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Hopper;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;

public class CraftHopper extends CraftLootable<HopperBlockEntity> implements Hopper {
   public CraftHopper(World world, HopperBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftHopper(CraftHopper state, Location location) {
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

   public CraftHopper copy() {
      return new CraftHopper(this, null);
   }

   public CraftHopper copy(Location location) {
      return new CraftHopper(this, location);
   }

   @Override
   public void setTransferCooldown(int cooldown) {
      Preconditions.checkArgument(cooldown >= 0, "Hooper transfer cooldown cannot be negative (" + cooldown + ")");
      this.getSnapshot().setCooldown(cooldown);
   }

   @Override
   public int getTransferCooldown() {
      return this.getSnapshot().cooldownTime;
   }
}
