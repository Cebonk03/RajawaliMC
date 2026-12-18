package org.apache.logging.log4j.status;

import java.util.Map;
import java.util.function.BiConsumer;

// $VF: synthetic class
final class StatusLogger$PropertiesUtilsDouble$$Lambda implements BiConsumer {
   private final Map arg$1;

   private StatusLogger$PropertiesUtilsDouble$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      StatusLogger.PropertiesUtilsDouble.lambda$normalizeProperties$0(this.arg$1, var1, var2);
   }
}
