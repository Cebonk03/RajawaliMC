package org.bukkit.craftbukkit.block;

import com.destroystokyo.paper.loottable.PaperLootableBlockInventory;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.bukkit.Location;
import org.bukkit.Nameable;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.loot.Lootable;

public abstract class CraftLootable<T extends RandomizableContainerBlockEntity>
   extends CraftContainer<T>
   implements Nameable,
   Lootable,
   PaperLootableBlockInventory {
   public CraftLootable(World world, T blockEntity) {
      super(world, blockEntity);
   }

   protected CraftLootable(CraftLootable<T> state, Location location) {
      super(state, location);
   }

   public void applyTo(T blockEntity) {
      super.applyTo(blockEntity);
      if (this.getSnapshot().lootTable == null) {
         blockEntity.setLootTable(null, 0L);
      }
   }

   @Override
   public Level getNMSWorld() {
      return ((CraftWorld)this.getWorld()).getHandle();
   }

   @Override
   public RandomizableContainer getRandomizableContainer() {
      return this.getSnapshot();
   }

   public abstract CraftLootable<T> copy();

   public abstract CraftLootable<T> copy(Location var1);
}
