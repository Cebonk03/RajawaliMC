package com.velocitypowered.natives.util;

import java.util.function.Supplier;

// $VF: synthetic class
final class NativeCodeLoader$Variant$$Lambda implements Supplier {
   private final Object arg$1;

   private NativeCodeLoader$Variant$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return NativeCodeLoader.Variant.lambda$new$0(this.arg$1);
   }
}
