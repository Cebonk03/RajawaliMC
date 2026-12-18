package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperSchoolableFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Cod;

public class CraftCod extends PaperSchoolableFish implements Cod {
   public CraftCod(CraftServer server, net.minecraft.world.entity.animal.fish.Cod entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.fish.Cod getHandle() {
      return (net.minecraft.world.entity.animal.fish.Cod)super.entity;
   }
}
