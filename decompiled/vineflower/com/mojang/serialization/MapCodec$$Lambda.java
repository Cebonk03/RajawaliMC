package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class MapCodec$$Lambda implements Function {
   private final Function arg$1;

   private MapCodec$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return MapCodec.lambda$dispatchStable$4(this.arg$1, var1);
   }
}
