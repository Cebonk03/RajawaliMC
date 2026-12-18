package net.minecraft;

import java.util.function.BiConsumer;

// $VF: synthetic class
final class SystemReport$$Lambda implements BiConsumer {
   private final StringBuilder arg$1;

   private SystemReport$$Lambda(StringBuilder var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      SystemReport.lambda$appendToCrashReportString$25(this.arg$1, (String)var1, (String)var2);
   }
}
