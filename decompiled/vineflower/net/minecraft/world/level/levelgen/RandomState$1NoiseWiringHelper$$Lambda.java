package net.minecraft.world.level.levelgen;

import java.util.function.Function;

// $VF: synthetic class
final class RandomState$1NoiseWiringHelper$$Lambda implements Function {
   private final NoiseWiringHelper arg$1;

   private RandomState$1NoiseWiringHelper$$Lambda(NoiseWiringHelper var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.wrapNew((DensityFunction)var1);
   }
}
