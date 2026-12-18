package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ThrownExpBottle;

public class CraftThrownExpBottle extends CraftThrowableProjectile implements ThrownExpBottle {
   public CraftThrownExpBottle(CraftServer server, ThrownExperienceBottle entity) {
      super(server, entity);
   }

   public ThrownExperienceBottle getHandle() {
      return (ThrownExperienceBottle)super.entity;
   }
}
