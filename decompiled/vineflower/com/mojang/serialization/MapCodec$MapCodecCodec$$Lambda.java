package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class MapCodec$MapCodecCodec$$Lambda implements Function {
   private final Object arg$1;

   private MapCodec$MapCodecCodec$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return MapCodec.MapCodecCodec.lambda$decode$0(this.arg$1, var1);
   }
}
