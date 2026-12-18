package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;

// $VF: synthetic class
final class Decoder$2$$Lambda implements Function {
   private final Function arg$1;

   private Decoder$2$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return <unrepresentable>.lambda$decode$0(this.arg$1, (Pair)var1);
   }
}
