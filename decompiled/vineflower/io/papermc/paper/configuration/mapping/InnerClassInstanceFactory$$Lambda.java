package io.papermc.paper.configuration.mapping;

import java.util.function.Supplier;

// $VF: synthetic class
final class InnerClassInstanceFactory$$Lambda implements Supplier {
   private final InnerClassInstanceFactory arg$1;

   private InnerClassInstanceFactory$$Lambda(InnerClassInstanceFactory var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$complete$0();
   }
}
