package com.mojang.serialization.codecs;

import com.mojang.serialization.DynamicOps;
import java.util.function.Function;

// $VF: synthetic class
final class EitherCodec$$Lambda implements Function {
   private final EitherCodec arg$1;
   private final DynamicOps arg$2;
   private final Object arg$3;

   private EitherCodec$$Lambda(EitherCodec var1, DynamicOps var2, Object var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$encode$4(this.arg$2, this.arg$3, var1);
   }
}
