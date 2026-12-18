package org.bukkit.entity;

public interface Skeleton extends AbstractSkeleton {
   boolean isConverting();

   int getConversionTime();

   void setConversionTime(int var1);

   int inPowderedSnowTime();

   @Deprecated(since = "1.11")
   enum SkeletonType {
      NORMAL,
      WITHER,
      STRAY,
      BOGGED,
      PARCHED;
   }
}
