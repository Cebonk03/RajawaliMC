package io.papermc.paper.configuration.serializer;

import java.util.function.Function;

// $VF: synthetic class
final class StringRepresentableSerializer$$Lambda implements Function {
   private final Class arg$1;

   private StringRepresentableSerializer$$Lambda(Class var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return StringRepresentableSerializer.lambda$createEntry$0(this.arg$1, (String)var1);
   }
}
