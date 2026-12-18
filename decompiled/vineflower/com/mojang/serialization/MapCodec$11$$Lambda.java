package com.mojang.serialization;

import java.util.function.Function;
import java.util.function.Supplier;

// $VF: synthetic class
final class MapCodec$11$$Lambda implements Function {
   private final Supplier arg$1;
   private final Object arg$2;

   private MapCodec$11$$Lambda(Supplier var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return <unrepresentable>.lambda$decode$0(this.arg$1, this.arg$2, var1);
   }
}
