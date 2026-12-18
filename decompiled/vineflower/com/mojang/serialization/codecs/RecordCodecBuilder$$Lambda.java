package com.mojang.serialization.codecs;

import com.mojang.serialization.Lifecycle;
import java.util.function.Function;

// $VF: synthetic class
final class RecordCodecBuilder$$Lambda implements Function {
   private final Lifecycle arg$1;

   private RecordCodecBuilder$$Lambda(Lifecycle var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return RecordCodecBuilder.lambda$point$4(this.arg$1, var1);
   }
}
