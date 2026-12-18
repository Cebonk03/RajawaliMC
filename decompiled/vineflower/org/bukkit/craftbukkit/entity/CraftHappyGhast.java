package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.HappyGhast;

public class CraftHappyGhast extends CraftAnimals implements HappyGhast {
   public CraftHappyGhast(CraftServer server, net.minecraft.world.entity.animal.happyghast.HappyGhast entity) {
      super(server, entity);
   }
}
