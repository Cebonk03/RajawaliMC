package net.minecraft.world.level.levelgen;

import java.util.function.Function;

// $VF: synthetic class
final class DensityFunctions$Shift$$Lambda implements Function {
   private DensityFunctions$Shift$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((DensityFunctions.Shift)var1).offsetNoise();
   }
}
