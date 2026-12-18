package oshi.util;

import java.util.function.Supplier;

// $VF: synthetic class
final class Memoizer$$Lambda implements Supplier {
   private Memoizer$$Lambda() {
   }

   @Override
   public Object get() {
      return Memoizer.queryExpirationConfig();
   }
}
