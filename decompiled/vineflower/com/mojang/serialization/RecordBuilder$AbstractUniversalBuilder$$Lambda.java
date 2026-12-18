package com.mojang.serialization;

import java.util.function.BiFunction;

// $VF: synthetic class
final class RecordBuilder$AbstractUniversalBuilder$$Lambda implements BiFunction {
   private final RecordBuilder.AbstractUniversalBuilder arg$1;
   private final Object arg$2;

   private RecordBuilder$AbstractUniversalBuilder$$Lambda(RecordBuilder.AbstractUniversalBuilder var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return this.arg$1.lambda$add$1(this.arg$2, var1, var2);
   }
}
