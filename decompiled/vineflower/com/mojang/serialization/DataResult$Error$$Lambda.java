package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class DataResult$Error$$Lambda implements Function {
   private final DataResult.Error arg$1;

   private DataResult$Error$$Lambda(DataResult.Error var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return DataResult.Error.lambda$ap$4(this.arg$1, var1);
   }
}
