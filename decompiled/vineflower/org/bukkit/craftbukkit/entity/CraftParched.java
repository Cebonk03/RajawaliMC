package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Parched;
import org.bukkit.entity.Skeleton;

public class CraftParched extends CraftAbstractSkeleton implements Parched {
   public CraftParched(CraftServer server, net.minecraft.world.entity.monster.skeleton.Parched entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.skeleton.Parched getHandle() {
      return (net.minecraft.world.entity.monster.skeleton.Parched)super.entity;
   }

   @Override
   public Skeleton.SkeletonType getSkeletonType() {
      return Skeleton.SkeletonType.PARCHED;
   }
}
