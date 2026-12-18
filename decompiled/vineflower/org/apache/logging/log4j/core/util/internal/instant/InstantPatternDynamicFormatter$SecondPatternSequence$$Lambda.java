package org.apache.logging.log4j.core.util.internal.instant;

import org.apache.logging.log4j.core.time.Instant;
import org.apache.logging.log4j.util.BiConsumer;

// $VF: synthetic class
final class InstantPatternDynamicFormatter$SecondPatternSequence$$Lambda implements BiConsumer {
   private final InstantPatternDynamicFormatter.SecondPatternSequence arg$1;

   private InstantPatternDynamicFormatter$SecondPatternSequence$$Lambda(InstantPatternDynamicFormatter.SecondPatternSequence var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      this.arg$1.formatFractionalDigits((StringBuilder)var1, (Instant)var2);
   }
}
