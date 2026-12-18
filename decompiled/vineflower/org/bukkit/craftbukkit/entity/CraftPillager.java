package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.entity.Pillager;
import org.bukkit.inventory.Inventory;

public class CraftPillager extends CraftIllager implements Pillager, CraftRangedEntity<net.minecraft.world.entity.monster.illager.Pillager> {
   public CraftPillager(CraftServer server, net.minecraft.world.entity.monster.illager.Pillager entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.illager.Pillager getHandle() {
      return (net.minecraft.world.entity.monster.illager.Pillager)super.entity;
   }

   @Override
   public Inventory getInventory() {
      return new CraftInventory(this.getHandle().inventory);
   }
}
