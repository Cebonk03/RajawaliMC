package org.jline.utils;

import java.util.function.Supplier;
import java.util.logging.Level;

// $VF: synthetic class
final class Log$$Lambda implements Supplier {
   private final Level arg$1;
   private final Object[] arg$2;

   private Log$$Lambda(Level var1, Object[] var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return Log.lambda$log$1(this.arg$1, this.arg$2);
   }
}
