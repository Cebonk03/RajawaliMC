package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Lectern;
import org.bukkit.craftbukkit.inventory.CraftInventoryLectern;
import org.bukkit.inventory.Inventory;

public class CraftLectern extends CraftBlockEntityState<LecternBlockEntity> implements Lectern {
   public CraftLectern(World world, LecternBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftLectern(CraftLectern state, Location location) {
      super(state, location);
   }

   @Override
   public int getPage() {
      return this.getSnapshot().getPage();
   }

   @Override
   public void setPage(int page) {
      this.getSnapshot().setPage(page);
   }

   @Override
   public Inventory getSnapshotInventory() {
      return new CraftInventoryLectern(this.getSnapshot().bookAccess);
   }

   @Override
   public Inventory getInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventoryLectern(this.getBlockEntity().bookAccess);
   }

   @Override
   public boolean update(boolean force, boolean applyPhysics) {
      boolean result = super.update(force, applyPhysics);
      if (result && this.getType() == Material.LECTERN && this.getWorldHandle() instanceof Level) {
         LecternBlock.signalPageChange(super.world.getHandle(), this.getPosition(), this.getHandle());
      }

      return result;
   }

   public CraftLectern copy() {
      return new CraftLectern(this, null);
   }

   public CraftLectern copy(Location location) {
      return new CraftLectern(this, location);
   }
}
