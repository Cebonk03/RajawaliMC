package io.papermc.paper.configuration.type.fallback;

import java.util.function.IntSupplier;

// $VF: synthetic class
final class FallbackValue$Int$$Lambda implements IntSupplier {
   private final FallbackValue.Int arg$1;

   private FallbackValue$Int$$Lambda(FallbackValue.Int var1) {
      this.arg$1 = var1;
   }

   @Override
   public int getAsInt() {
      return this.arg$1.fallback();
   }
}
