package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.WindCharge;

public class CraftWindCharge extends CraftAbstractWindCharge implements WindCharge {
   public CraftWindCharge(CraftServer server, net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge getHandle() {
      return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge)super.entity;
   }
}
