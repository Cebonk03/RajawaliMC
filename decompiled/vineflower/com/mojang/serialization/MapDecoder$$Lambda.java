package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class MapDecoder$$Lambda implements Function {
   private final MapDecoder arg$1;
   private final DynamicOps arg$2;

   private MapDecoder$$Lambda(MapDecoder var1, DynamicOps var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$compressedDecode$1(this.arg$2, (MapLike)var1);
   }
}
