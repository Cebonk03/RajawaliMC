package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import java.util.function.Function;

// $VF: synthetic class
final class ListCodec$DecoderState$$Lambda implements Function {
   private final Pair arg$1;

   private ListCodec$DecoderState$$Lambda(Pair var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ListCodec.DecoderState.lambda$build$3(this.arg$1, (Unit)var1);
   }
}
