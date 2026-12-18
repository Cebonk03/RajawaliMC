package com.mojang.serialization;

import java.util.function.Function;

// $VF: synthetic class
final class RecordBuilder$AbstractStringBuilder$$Lambda implements Function {
   private final RecordBuilder.AbstractStringBuilder arg$1;
   private final DataResult arg$2;

   private RecordBuilder$AbstractStringBuilder$$Lambda(RecordBuilder.AbstractStringBuilder var1, DataResult var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$add$4(this.arg$2, (String)var1);
   }
}
