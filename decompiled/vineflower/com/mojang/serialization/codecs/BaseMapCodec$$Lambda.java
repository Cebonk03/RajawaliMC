package com.mojang.serialization.codecs;

import java.util.function.UnaryOperator;

// $VF: synthetic class
final class BaseMapCodec$$Lambda implements UnaryOperator {
   private final Object arg$1;

   private BaseMapCodec$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return BaseMapCodec.lambda$decode$7(this.arg$1, (String)var1);
   }
}
