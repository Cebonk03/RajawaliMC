package org.apache.logging.log4j.core.util.internal.instant;

import java.util.function.Supplier;

// $VF: synthetic class
final class InstantPatternThreadLocalCachedFormatter$$Lambda implements Supplier {
   private InstantPatternThreadLocalCachedFormatter$$Lambda() {
   }

   @Override
   public Object get() {
      return InstantPatternThreadLocalCachedFormatter.createEpochInstantAndBuffer();
   }
}
