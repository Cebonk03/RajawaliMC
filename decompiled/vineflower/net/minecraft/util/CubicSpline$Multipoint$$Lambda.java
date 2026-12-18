package net.minecraft.util;

import java.util.function.IntPredicate;

// $VF: synthetic class
final class CubicSpline$Multipoint$$Lambda implements IntPredicate {
   private final float arg$1;
   private final float[] arg$2;

   private CubicSpline$Multipoint$$Lambda(float var1, float[] var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public boolean test(int var1) {
      return CubicSpline.Multipoint.lambda$findIntervalStart$0(this.arg$1, this.arg$2, var1);
   }
}
