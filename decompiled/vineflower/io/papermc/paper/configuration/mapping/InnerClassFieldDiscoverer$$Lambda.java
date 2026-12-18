package io.papermc.paper.configuration.mapping;

import java.util.function.Supplier;

// $VF: synthetic class
final class InnerClassFieldDiscoverer$$Lambda implements Supplier {
   private final Supplier arg$1;

   private InnerClassFieldDiscoverer$$Lambda(Supplier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return InnerClassFieldDiscoverer.lambda$discover$0(this.arg$1);
   }
}
