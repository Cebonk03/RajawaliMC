package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EnderPearl;

public class CraftEnderPearl extends CraftThrowableProjectile implements EnderPearl {
   public CraftEnderPearl(CraftServer server, ThrownEnderpearl entity) {
      super(server, entity);
   }

   public ThrownEnderpearl getHandle() {
      return (ThrownEnderpearl)super.entity;
   }
}
