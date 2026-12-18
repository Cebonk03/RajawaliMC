package com.mojang.serialization.codecs;

import java.util.Map;
import java.util.function.Function;

// $VF: synthetic class
final class UnboundedMapCodec$$Lambda implements Function {
   private final Object arg$1;

   private UnboundedMapCodec$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return UnboundedMapCodec.lambda$decode$1(this.arg$1, (Map)var1);
   }
}
