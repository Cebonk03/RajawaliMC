package com.mojang.serialization.codecs;

import com.mojang.serialization.DynamicOps;
import java.util.function.Function;

// $VF: synthetic class
final class PrimitiveCodec$$Lambda implements Function {
   private final DynamicOps arg$1;

   private PrimitiveCodec$$Lambda(DynamicOps var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return PrimitiveCodec.lambda$decode$0(this.arg$1, var1);
   }
}
