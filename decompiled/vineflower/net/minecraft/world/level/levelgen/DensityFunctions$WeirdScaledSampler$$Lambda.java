package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;

// $VF: synthetic class
final class DensityFunctions$WeirdScaledSampler$$Lambda implements Function3 {
   private DensityFunctions$WeirdScaledSampler$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new DensityFunctions.WeirdScaledSampler(
         (DensityFunction)var1, (DensityFunction.NoiseHolder)var2, (DensityFunctions.WeirdScaledSampler.RarityValueMapper)var3
      );
   }
}
