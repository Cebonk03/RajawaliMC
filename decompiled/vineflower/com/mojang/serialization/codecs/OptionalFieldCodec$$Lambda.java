package com.mojang.serialization.codecs;

import java.util.Optional;
import java.util.function.Function;

// $VF: synthetic class
final class OptionalFieldCodec$$Lambda implements Function {
   private OptionalFieldCodec$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return Optional.of(var1);
   }
}
