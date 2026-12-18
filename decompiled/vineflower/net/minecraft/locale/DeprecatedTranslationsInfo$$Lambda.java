package net.minecraft.locale;

import java.util.Map;
import java.util.function.BiConsumer;

// $VF: synthetic class
final class DeprecatedTranslationsInfo$$Lambda implements BiConsumer {
   private final Map arg$1;

   private DeprecatedTranslationsInfo$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      DeprecatedTranslationsInfo.lambda$applyToMap$2(this.arg$1, (String)var1, (String)var2);
   }
}
