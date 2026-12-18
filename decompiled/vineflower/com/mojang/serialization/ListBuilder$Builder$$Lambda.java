package com.mojang.serialization;

import com.google.common.collect.ImmutableList;
import java.util.function.Function;

// $VF: synthetic class
final class ListBuilder$Builder$$Lambda implements Function {
   private final ListBuilder.Builder arg$1;
   private final Object arg$2;

   private ListBuilder$Builder$$Lambda(ListBuilder.Builder var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$build$3(this.arg$2, (ImmutableList.Builder)var1);
   }
}
