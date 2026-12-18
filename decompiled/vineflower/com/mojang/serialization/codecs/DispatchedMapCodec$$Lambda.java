package com.mojang.serialization.codecs;

import java.util.function.UnaryOperator;

// $VF: synthetic class
final class DispatchedMapCodec$$Lambda implements UnaryOperator {
   private final Object arg$1;

   private DispatchedMapCodec$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return DispatchedMapCodec.lambda$decode$4(this.arg$1, (String)var1);
   }
}
