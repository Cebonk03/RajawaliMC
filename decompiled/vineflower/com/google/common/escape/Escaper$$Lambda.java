package com.google.common.escape;

import com.google.common.base.Function;

// $VF: synthetic class
final class Escaper$$Lambda implements Function {
   private final Escaper arg$1;

   private Escaper$$Lambda(Escaper var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.escape((String)var1);
   }
}
