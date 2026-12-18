package org.jline.terminal;

import java.util.function.Predicate;
import org.jline.terminal.spi.SystemStream;
import org.jline.terminal.spi.TerminalProvider;

// $VF: synthetic class
final class TerminalBuilder$$Lambda implements Predicate {
   private final SystemStream arg$1;

   private TerminalBuilder$$Lambda(SystemStream var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return TerminalBuilder.lambda$doBuild$4(this.arg$1, (TerminalProvider)var1);
   }
}
