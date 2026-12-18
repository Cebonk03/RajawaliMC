package io.papermc.paper.configuration.type.fallback;

import java.util.Map;

// $VF: synthetic class
final class FallbackValueSerializer$$Lambda implements FallbackValueSerializer.FallbackCreator {
   private FallbackValueSerializer$$Lambda() {
   }

   @Override
   public FallbackValue create(Map var1, Object var2) {
      return new AutosavePeriod(var1, var2);
   }
}
