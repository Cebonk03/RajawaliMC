package com.mojang.math;

import java.util.function.Function;
import net.minecraft.core.Direction;

// $VF: synthetic class
final class OctahedralGroup$$Lambda implements Function {
   private final OctahedralGroup arg$1;

   private OctahedralGroup$$Lambda(OctahedralGroup var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$initializeRotationDirections$5((Direction)var1);
   }
}
