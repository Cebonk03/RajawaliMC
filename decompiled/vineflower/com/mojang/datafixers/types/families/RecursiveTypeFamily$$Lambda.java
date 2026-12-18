package com.mojang.datafixers.types.families;

import java.util.function.Supplier;

// $VF: synthetic class
final class RecursiveTypeFamily$$Lambda implements Supplier {
   private final RecursiveTypeFamily arg$1;
   private final int arg$2;

   private RecursiveTypeFamily$$Lambda(RecursiveTypeFamily var1, int var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$apply$1(this.arg$2);
   }
}
