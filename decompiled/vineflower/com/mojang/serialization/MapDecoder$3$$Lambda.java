package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class MapDecoder$3$$Lambda implements Function {
   private final Function arg$1;

   private MapDecoder$3$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return <unrepresentable>.lambda$decode$0(this.arg$1, var1);
   }
}
