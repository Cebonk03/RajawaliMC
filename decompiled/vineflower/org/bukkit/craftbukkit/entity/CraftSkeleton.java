package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Skeleton;

public class CraftSkeleton extends CraftAbstractSkeleton implements Skeleton {
   public CraftSkeleton(CraftServer server, net.minecraft.world.entity.monster.skeleton.Skeleton entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.skeleton.Skeleton getHandle() {
      return (net.minecraft.world.entity.monster.skeleton.Skeleton)super.entity;
   }

   @Override
   public boolean isConverting() {
      return this.getHandle().isFreezeConverting();
   }

   @Override
   public int getConversionTime() {
      Preconditions.checkState(this.isConverting(), "Entity is not converting");
      return this.getHandle().conversionTime;
   }

   @Override
   public void setConversionTime(int time) {
      if (time < 0) {
         this.getHandle().conversionTime = -1;
         this.getHandle().getEntityData().set(net.minecraft.world.entity.monster.skeleton.Skeleton.DATA_STRAY_CONVERSION_ID, false);
      } else {
         this.getHandle().startFreezeConversion(time);
      }
   }

   @Override
   public Skeleton.SkeletonType getSkeletonType() {
      return Skeleton.SkeletonType.NORMAL;
   }

   @Override
   public int inPowderedSnowTime() {
      return this.getHandle().inPowderSnowTime;
   }
}
