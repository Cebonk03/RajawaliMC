package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function6;

// $VF: synthetic class
final class DensityFunctions$ShiftedNoise$$Lambda implements Function6 {
   private DensityFunctions$ShiftedNoise$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new DensityFunctions.ShiftedNoise(
         (DensityFunction)var1, (DensityFunction)var2, (DensityFunction)var3, (Double)var4, (Double)var5, (DensityFunction.NoiseHolder)var6
      );
   }
}
