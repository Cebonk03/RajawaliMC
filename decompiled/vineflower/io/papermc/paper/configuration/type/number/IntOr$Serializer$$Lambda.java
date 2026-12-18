package io.papermc.paper.configuration.type.number;

import java.util.OptionalInt;
import java.util.function.Predicate;

// $VF: synthetic class
final class IntOr$Serializer$$Lambda implements Predicate {
   private IntOr$Serializer$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return ((OptionalInt)var1).isEmpty();
   }
}
