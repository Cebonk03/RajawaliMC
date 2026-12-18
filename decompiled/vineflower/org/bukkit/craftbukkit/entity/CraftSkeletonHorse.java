package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Horse;
import org.bukkit.entity.SkeletonHorse;

public class CraftSkeletonHorse extends CraftAbstractHorse implements SkeletonHorse {
   public CraftSkeletonHorse(CraftServer server, net.minecraft.world.entity.animal.equine.SkeletonHorse entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.animal.equine.SkeletonHorse getHandle() {
      return (net.minecraft.world.entity.animal.equine.SkeletonHorse)super.entity;
   }

   @Override
   public Horse.Variant getVariant() {
      return Horse.Variant.SKELETON_HORSE;
   }

   @Override
   public boolean isTrapped() {
      return this.getHandle().isTrap();
   }

   @Override
   public void setTrapped(boolean trapped) {
      this.getHandle().setTrap(trapped);
   }

   @Override
   public int getTrapTime() {
      return this.getHandle().trapTime;
   }

   @Override
   public void setTrapTime(int trapTime) {
      this.getHandle().trapTime = trapTime;
   }
}
