package com.google.common.collect;

import java.util.function.Function;

// $VF: synthetic class
final class CollectCollectors$$Lambda implements Function {
   private CollectCollectors$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ImmutableMap.Builder)var1).buildOrThrow();
   }
}
