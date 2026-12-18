package org.apache.logging.log4j.core.config;

import java.util.function.Supplier;

// $VF: synthetic class
final class LoggerConfig$$Lambda implements Supplier {
   private LoggerConfig$$Lambda() {
   }

   @Override
   public Object get() {
      return LoggerConfig.createDefaultLogEventFactory();
   }
}
