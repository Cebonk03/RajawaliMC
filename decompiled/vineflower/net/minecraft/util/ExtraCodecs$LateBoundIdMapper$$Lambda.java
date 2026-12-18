package net.minecraft.util;

import com.google.common.collect.BiMap;
import java.util.function.Function;

// $VF: synthetic class
final class ExtraCodecs$LateBoundIdMapper$$Lambda implements Function {
   private final BiMap arg$1;

   private ExtraCodecs$LateBoundIdMapper$$Lambda(BiMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get(var1);
   }
}
