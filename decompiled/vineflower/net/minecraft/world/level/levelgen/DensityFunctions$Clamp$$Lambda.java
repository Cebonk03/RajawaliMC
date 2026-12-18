package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;

// $VF: synthetic class
final class DensityFunctions$Clamp$$Lambda implements Function3 {
   private DensityFunctions$Clamp$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new DensityFunctions.Clamp((DensityFunction)var1, (Double)var2, (Double)var3);
   }
}
