package io.papermc.paper.configuration.type.number;

import java.util.OptionalDouble;
import java.util.function.Predicate;

// $VF: synthetic class
final class DoubleOr$Serializer$$Lambda implements Predicate {
   private DoubleOr$Serializer$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return ((OptionalDouble)var1).isEmpty();
   }
}
