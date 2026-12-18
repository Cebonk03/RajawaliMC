package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.loottable.PaperLootableEntityInventory;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import org.bukkit.craftbukkit.CraftServer;

public abstract class CraftMinecartContainer extends CraftMinecart implements PaperLootableEntityInventory {
   public CraftMinecartContainer(CraftServer server, AbstractMinecart entity) {
      super(server, entity);
   }

   public AbstractMinecartContainer getHandle() {
      return (AbstractMinecartContainer)super.entity;
   }
}
