package org.jline.utils;

import java.util.Map;
import java.util.function.Consumer;

// $VF: synthetic class
final class InfoCmp$$Lambda implements Consumer {
   private final Map arg$1;

   private InfoCmp$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      InfoCmp.lambda$getCapabilitiesByName$2(this.arg$1, (String)var1);
   }
}
