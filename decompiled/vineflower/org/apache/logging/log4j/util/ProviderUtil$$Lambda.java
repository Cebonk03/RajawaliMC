package org.apache.logging.log4j.util;

import org.apache.logging.log4j.simple.internal.SimpleProvider;

// $VF: synthetic class
final class ProviderUtil$$Lambda implements java.util.function.Supplier {
   private ProviderUtil$$Lambda() {
   }

   @Override
   public Object get() {
      return new SimpleProvider();
   }
}
