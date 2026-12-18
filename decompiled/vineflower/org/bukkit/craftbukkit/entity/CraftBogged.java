package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperShearable;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Bogged;
import org.bukkit.entity.Skeleton;

public class CraftBogged extends CraftAbstractSkeleton implements Bogged, PaperShearable {
   public CraftBogged(CraftServer server, net.minecraft.world.entity.monster.skeleton.Bogged entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.skeleton.Bogged getHandle() {
      return (net.minecraft.world.entity.monster.skeleton.Bogged)super.entity;
   }

   @Override
   public Skeleton.SkeletonType getSkeletonType() {
      return Skeleton.SkeletonType.BOGGED;
   }

   @Override
   public boolean isSheared() {
      return this.getHandle().isSheared();
   }

   @Override
   public void setSheared(boolean flag) {
      this.getHandle().setSheared(flag);
   }
}
