package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Drowned;

public class CraftDrowned extends CraftZombie implements Drowned, CraftRangedEntity<net.minecraft.world.entity.monster.zombie.Drowned> {
   public CraftDrowned(CraftServer server, net.minecraft.world.entity.monster.zombie.Drowned entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.zombie.Drowned getHandle() {
      return (net.minecraft.world.entity.monster.zombie.Drowned)super.entity;
   }
}
