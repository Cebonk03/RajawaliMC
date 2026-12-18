package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class OptionalDynamic$$Lambda implements Function {
   private final Decoder arg$1;

   private OptionalDynamic$$Lambda(Decoder var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return OptionalDynamic.lambda$decode$4(this.arg$1, (Dynamic)var1);
   }
}
