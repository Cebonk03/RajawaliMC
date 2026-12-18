package org.apache.logging.log4j.core.pattern;

import java.util.function.Function;

// $VF: synthetic class
final class ThrowablePropertyRendererFactory$$Lambda implements ThrowableRenderer {
   private final Function arg$1;

   private ThrowablePropertyRendererFactory$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public void renderThrowable(StringBuilder var1, Throwable var2, String var3) {
      ThrowablePropertyRendererFactory.lambda$createFileNameRenderer$6(this.arg$1, var1, var2, var3);
   }
}
