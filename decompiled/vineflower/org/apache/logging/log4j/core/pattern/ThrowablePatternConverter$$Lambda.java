package org.apache.logging.log4j.core.pattern;

import java.util.function.Function;
import org.apache.logging.log4j.core.LogEvent;

// $VF: synthetic class
final class ThrowablePatternConverter$$Lambda implements Function {
   private final String arg$1;

   private ThrowablePatternConverter$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ThrowablePatternConverter.lambda$createEffectiveLineSeparator$1(this.arg$1, (LogEvent)var1);
   }
}
