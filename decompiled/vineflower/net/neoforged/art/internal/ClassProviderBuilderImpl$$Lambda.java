package net.neoforged.art.internal;

import java.util.function.Function;

// $VF: synthetic class
final class ClassProviderBuilderImpl$$Lambda implements Function {
   private final byte[] arg$1;

   private ClassProviderBuilderImpl$$Lambda(byte[] var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return ClassProviderBuilderImpl.lambda$addClass$1(this.arg$1, (String)var1);
   }
}
