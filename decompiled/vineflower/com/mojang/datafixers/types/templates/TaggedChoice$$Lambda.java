package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;

// $VF: synthetic class
final class TaggedChoice$$Lambda implements Function {
   private final TaggedChoice arg$1;

   private TaggedChoice$$Lambda(TaggedChoice var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$apply$0((Pair)var1);
   }
}
