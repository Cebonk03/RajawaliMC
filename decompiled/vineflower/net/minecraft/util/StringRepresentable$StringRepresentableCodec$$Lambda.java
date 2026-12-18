package net.minecraft.util;

import java.util.function.IntFunction;

// $VF: synthetic class
final class StringRepresentable$StringRepresentableCodec$$Lambda implements IntFunction {
   private final StringRepresentable[] arg$1;

   private StringRepresentable$StringRepresentableCodec$$Lambda(StringRepresentable[] var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(int var1) {
      return StringRepresentable.StringRepresentableCodec.lambda$new$0(this.arg$1, var1);
   }
}
