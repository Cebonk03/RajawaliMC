package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.PolarBear;

public class CraftPolarBear extends CraftAnimals implements PolarBear {
   public CraftPolarBear(CraftServer server, net.minecraft.world.entity.animal.polarbear.PolarBear entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.polarbear.PolarBear getHandle() {
      return (net.minecraft.world.entity.animal.polarbear.PolarBear)super.entity;
   }

   @Override
   public boolean isStanding() {
      return this.getHandle().isStanding();
   }

   @Override
   public void setStanding(boolean standing) {
      this.getHandle().setStanding(standing);
   }
}
