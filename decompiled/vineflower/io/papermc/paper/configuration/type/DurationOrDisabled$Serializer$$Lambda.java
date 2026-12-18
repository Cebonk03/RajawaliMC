package io.papermc.paper.configuration.type;

import java.util.function.Function;

// $VF: synthetic class
final class DurationOrDisabled$Serializer$$Lambda implements Function {
   private DurationOrDisabled$Serializer$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Duration)var1).value();
   }
}
