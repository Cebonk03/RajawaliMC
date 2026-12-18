package net.minecraft.server.network;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class Filterable$$Lambda implements BiFunction {
   private Filterable$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new Filterable<>(var1, (Optional<Object>)var2);
   }
}
