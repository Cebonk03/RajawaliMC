package org.apache.logging.log4j.core.util;

import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.util.Supplier;

// $VF: synthetic class
final class BasicAuthorizationProvider$$Lambda implements Supplier {
   private final PropertiesUtil arg$1;

   private BasicAuthorizationProvider$$Lambda(PropertiesUtil var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return BasicAuthorizationProvider.lambda$new$2(this.arg$1);
   }
}
