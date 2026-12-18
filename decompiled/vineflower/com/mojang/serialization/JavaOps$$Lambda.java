package com.mojang.serialization;

import java.util.function.Supplier;

// $VF: synthetic class
final class JavaOps$$Lambda implements Supplier {
   private final Object arg$1;

   private JavaOps$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return JavaOps.lambda$getList$15(this.arg$1);
   }
}
