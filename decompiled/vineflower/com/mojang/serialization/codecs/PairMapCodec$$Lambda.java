package com.mojang.serialization.codecs;

import java.util.function.Function;

// $VF: synthetic class
final class PairMapCodec$$Lambda implements Function {
   private final Object arg$1;

   private PairMapCodec$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return PairMapCodec.lambda$decode$0(this.arg$1, var1);
   }
}
