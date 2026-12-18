package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.AbstractWindCharge;
import org.bukkit.event.entity.EntityRemoveEvent;

public abstract class CraftAbstractWindCharge extends CraftFireball implements AbstractWindCharge {
   public CraftAbstractWindCharge(CraftServer server, net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge getHandle() {
      return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge)super.entity;
   }

   @Override
   public void explode() {
      this.getHandle().explode(this.getHandle().position());
      this.getHandle().discard(EntityRemoveEvent.Cause.EXPLODE);
   }
}
