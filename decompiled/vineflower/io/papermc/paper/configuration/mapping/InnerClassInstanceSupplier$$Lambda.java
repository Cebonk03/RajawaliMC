package io.papermc.paper.configuration.mapping;

import java.util.function.Supplier;

// $VF: synthetic class
final class InnerClassInstanceSupplier$$Lambda implements Supplier {
   private final InnerClassInstanceSupplier arg$1;
   private final Class arg$2;

   private InnerClassInstanceSupplier$$Lambda(InnerClassInstanceSupplier var1, Class var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$apply$0(this.arg$2);
   }
}
