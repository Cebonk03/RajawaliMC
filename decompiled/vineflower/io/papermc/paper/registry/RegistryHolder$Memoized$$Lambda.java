package io.papermc.paper.registry;

import com.google.common.base.Supplier;

// $VF: synthetic class
final class RegistryHolder$Memoized$$Lambda implements Supplier {
   private final java.util.function.Supplier arg$1;

   private RegistryHolder$Memoized$$Lambda(java.util.function.Supplier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.get();
   }
}
