package com.mojang.serialization.codecs;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;

// $VF: synthetic class
final class EitherMapCodec$$Lambda implements Function {
   private final EitherMapCodec arg$1;
   private final DynamicOps arg$2;
   private final RecordBuilder arg$3;

   private EitherMapCodec$$Lambda(EitherMapCodec var1, DynamicOps var2, RecordBuilder var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$encode$2(this.arg$2, this.arg$3, var1);
   }
}
