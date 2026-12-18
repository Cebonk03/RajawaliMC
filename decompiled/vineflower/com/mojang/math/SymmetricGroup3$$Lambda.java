package com.mojang.math;

import java.util.function.Predicate;

// $VF: synthetic class
final class SymmetricGroup3$$Lambda implements Predicate {
   private final SymmetricGroup3 arg$1;

   private SymmetricGroup3$$Lambda(SymmetricGroup3 var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return SymmetricGroup3.lambda$static$2(this.arg$1, (SymmetricGroup3)var1);
   }
}
