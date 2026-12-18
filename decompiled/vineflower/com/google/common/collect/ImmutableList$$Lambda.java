package com.google.common.collect;

import java.util.function.IntFunction;

// $VF: synthetic class
final class ImmutableList$$Lambda implements IntFunction {
   private final ImmutableList arg$1;

   private ImmutableList$$Lambda(ImmutableList var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(int var1) {
      return this.arg$1.get(var1);
   }
}
