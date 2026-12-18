package org.apache.logging.log4j.core.selector;

import java.util.function.Function;
import org.apache.logging.log4j.core.LoggerContext;

// $VF: synthetic class
final class ClassLoaderContextSelector$$Lambda implements Function {
   private final LoggerContext arg$1;

   private ClassLoaderContextSelector$$Lambda(LoggerContext var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ClassLoaderContextSelector.lambda$locateContext$1(this.arg$1, (String)var1);
   }
}
