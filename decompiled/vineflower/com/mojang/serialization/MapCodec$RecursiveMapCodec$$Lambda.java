package com.mojang.serialization;

import com.google.common.base.Supplier;
import java.util.function.Function;

// $VF: synthetic class
final class MapCodec$RecursiveMapCodec$$Lambda implements Supplier {
   private final MapCodec.RecursiveMapCodec arg$1;
   private final Function arg$2;

   private MapCodec$RecursiveMapCodec$$Lambda(MapCodec.RecursiveMapCodec var1, Function var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$new$0(this.arg$2);
   }
}
