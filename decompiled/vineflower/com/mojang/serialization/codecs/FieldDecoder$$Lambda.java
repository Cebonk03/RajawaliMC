package com.mojang.serialization.codecs;

import com.mojang.serialization.MapLike;
import java.util.function.Supplier;

// $VF: synthetic class
final class FieldDecoder$$Lambda implements Supplier {
   private final FieldDecoder arg$1;
   private final MapLike arg$2;

   private FieldDecoder$$Lambda(FieldDecoder var1, MapLike var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$decode$0(this.arg$2);
   }
}
