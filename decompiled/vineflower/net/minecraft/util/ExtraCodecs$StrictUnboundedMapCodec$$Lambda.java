package net.minecraft.util;

import java.util.Map;
import java.util.function.Function;

// $VF: synthetic class
final class ExtraCodecs$StrictUnboundedMapCodec$$Lambda implements Function {
   private final Object arg$1;

   private ExtraCodecs$StrictUnboundedMapCodec$$Lambda(Object var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ExtraCodecs.StrictUnboundedMapCodec.lambda$decode$3(this.arg$1, (Map)var1);
   }
}
