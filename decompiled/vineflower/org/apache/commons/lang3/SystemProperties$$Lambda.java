package org.apache.commons.lang3;

import java.util.function.Supplier;

// $VF: synthetic class
final class SystemProperties$$Lambda implements Supplier {
   private final String arg$1;

   private SystemProperties$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return SystemProperties.lambda$getProperty$0(this.arg$1);
   }
}
