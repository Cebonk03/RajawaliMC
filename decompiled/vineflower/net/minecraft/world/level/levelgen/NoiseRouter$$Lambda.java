package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function15;

// $VF: synthetic class
final class NoiseRouter$$Lambda implements Function15 {
   private NoiseRouter$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1,
      Object var2,
      Object var3,
      Object var4,
      Object var5,
      Object var6,
      Object var7,
      Object var8,
      Object var9,
      Object var10,
      Object var11,
      Object var12,
      Object var13,
      Object var14,
      Object var15
   ) {
      return new NoiseRouter(
         (DensityFunction)var1,
         (DensityFunction)var2,
         (DensityFunction)var3,
         (DensityFunction)var4,
         (DensityFunction)var5,
         (DensityFunction)var6,
         (DensityFunction)var7,
         (DensityFunction)var8,
         (DensityFunction)var9,
         (DensityFunction)var10,
         (DensityFunction)var11,
         (DensityFunction)var12,
         (DensityFunction)var13,
         (DensityFunction)var14,
         (DensityFunction)var15
      );
   }
}
