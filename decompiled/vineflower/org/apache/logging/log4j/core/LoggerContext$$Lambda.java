package org.apache.logging.log4j.core;

import java.util.function.BiFunction;
import org.apache.logging.log4j.message.MessageFactory;

// $VF: synthetic class
final class LoggerContext$$Lambda implements BiFunction {
   private final LoggerContext arg$1;

   private LoggerContext$$Lambda(LoggerContext var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return this.arg$1.newInstance((String)var1, (MessageFactory)var2);
   }
}
