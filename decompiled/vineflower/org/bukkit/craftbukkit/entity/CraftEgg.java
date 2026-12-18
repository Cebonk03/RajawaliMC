package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Egg;

public class CraftEgg extends CraftThrowableProjectile implements Egg {
   public CraftEgg(CraftServer server, ThrownEgg entity) {
      super(server, entity);
   }

   public ThrownEgg getHandle() {
      return (ThrownEgg)super.entity;
   }
}
