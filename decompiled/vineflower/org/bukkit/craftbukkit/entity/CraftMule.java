package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Mule;

public class CraftMule extends CraftChestedHorse implements Mule {
   public CraftMule(CraftServer server, net.minecraft.world.entity.animal.equine.Mule entity) {
      super(server, entity);
   }

   @Override
   public Horse.Variant getVariant() {
      return Horse.Variant.MULE;
   }
}
