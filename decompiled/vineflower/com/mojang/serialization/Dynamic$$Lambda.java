package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class Dynamic$$Lambda implements Function {
   private final Dynamic arg$1;

   private Dynamic$$Lambda(Dynamic var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$asStreamOpt$6(var1);
   }
}
