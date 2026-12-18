package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BrewingStand;
import org.bukkit.craftbukkit.inventory.CraftInventoryBrewer;
import org.bukkit.inventory.BrewerInventory;

public class CraftBrewingStand extends CraftContainer<BrewingStandBlockEntity> implements BrewingStand {
   public CraftBrewingStand(World world, BrewingStandBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftBrewingStand(CraftBrewingStand state, Location location) {
      super(state, location);
   }

   @Override
   public BrewerInventory getSnapshotInventory() {
      return new CraftInventoryBrewer(this.getSnapshot());
   }

   @Override
   public BrewerInventory getInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventoryBrewer(this.getBlockEntity());
   }

   @Override
   public int getBrewingTime() {
      return this.getSnapshot().brewTime;
   }

   @Override
   public void setBrewingTime(int brewTime) {
      this.getSnapshot().brewTime = brewTime;
   }

   @Override
   public void setRecipeBrewTime(int recipeBrewTime) {
      Preconditions.checkArgument(recipeBrewTime > 0, "recipeBrewTime must be positive");
      this.getSnapshot().recipeBrewTime = recipeBrewTime;
   }

   @Override
   public int getRecipeBrewTime() {
      return this.getSnapshot().recipeBrewTime;
   }

   @Override
   public int getFuelLevel() {
      return this.getSnapshot().fuel;
   }

   @Override
   public void setFuelLevel(int level) {
      this.getSnapshot().fuel = level;
   }

   public CraftBrewingStand copy() {
      return new CraftBrewingStand(this, null);
   }

   public CraftBrewingStand copy(Location location) {
      return new CraftBrewingStand(this, location);
   }
}
