package org.apache.logging.log4j.core.util.internal;

import java.lang.ref.WeakReference;
import java.util.function.Function;

// $VF: synthetic class
final class InternalLoggerRegistry$$Lambda implements Function {
   private InternalLoggerRegistry$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return InternalLoggerRegistry.lambda$getLoggers$2((WeakReference)var1);
   }
}
