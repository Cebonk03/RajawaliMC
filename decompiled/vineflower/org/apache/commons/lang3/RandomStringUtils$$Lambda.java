package org.apache.commons.lang3;

import java.util.function.Supplier;

// $VF: synthetic class
final class RandomStringUtils$$Lambda implements Supplier {
   private RandomStringUtils$$Lambda() {
   }

   @Override
   public Object get() {
      return RandomUtils.secureStrong();
   }
}
