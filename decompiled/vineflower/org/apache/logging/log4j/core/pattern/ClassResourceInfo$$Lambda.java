package org.apache.logging.log4j.core.pattern;

import java.util.function.Consumer;

// $VF: synthetic class
final class ClassResourceInfo$$Lambda implements Consumer {
   private final String arg$1;
   private final String arg$2;
   private final String arg$3;

   private ClassResourceInfo$$Lambda(String var1, String var2, String var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(Object var1) {
      ClassResourceInfo.lambda$new$1(this.arg$1, this.arg$2, this.arg$3, (StringBuilder)var1);
   }
}
