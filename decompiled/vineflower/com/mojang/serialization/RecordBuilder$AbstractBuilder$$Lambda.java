package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class RecordBuilder$AbstractBuilder$$Lambda implements Function {
   private final Object arg$1;

   private RecordBuilder$AbstractBuilder$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return RecordBuilder.AbstractBuilder.lambda$withErrorsFrom$1(this.arg$1, var1);
   }
}
