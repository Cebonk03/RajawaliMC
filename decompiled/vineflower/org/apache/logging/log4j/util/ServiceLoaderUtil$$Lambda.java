package org.apache.logging.log4j.util;

import java.util.Collection;
import java.util.function.Predicate;

// $VF: synthetic class
final class ServiceLoaderUtil$$Lambda implements Predicate {
   private final Collection arg$1;

   private ServiceLoaderUtil$$Lambda(Collection var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return ServiceLoaderUtil.lambda$safeStream$0(this.arg$1, var1);
   }
}
