package net.minecraft.world.level.levelgen.synth;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import java.util.function.Consumer;

// $VF: synthetic class
final class NormalNoise$NoiseParameters$$Lambda implements Consumer {
   private final double arg$1;

   private NormalNoise$NoiseParameters$$Lambda(double var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      NormalNoise.NoiseParameters.lambda$new$1(this.arg$1, (DoubleArrayList)var1);
   }
}
