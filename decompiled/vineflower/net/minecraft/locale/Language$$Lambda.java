package net.minecraft.locale;

import java.util.Map;
import java.util.function.BiConsumer;

// $VF: synthetic class
final class Language$$Lambda implements BiConsumer {
   private final Map arg$1;

   private Language$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      this.arg$1.put((String)var1, (String)var2);
   }
}
