package org.apache.logging.log4j.core.impl;

import java.util.function.Supplier;

// $VF: synthetic class
final class Log4jProvider$$Lambda implements Supplier {
   private final Log4jProvider arg$1;

   private Log4jProvider$$Lambda(Log4jProvider var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.createThreadContextMap();
   }
}
