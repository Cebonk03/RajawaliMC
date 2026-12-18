package org.apache.commons.lang3;

import java.util.function.Supplier;

// $VF: synthetic class
final class Validate$$Lambda implements Supplier {
   private final String arg$1;
   private final Object[] arg$2;

   private Validate$$Lambda(String var1, Object[] var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return Validate.lambda$toSupplier$1(this.arg$1, this.arg$2);
   }
}
