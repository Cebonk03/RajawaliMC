package net.minecraft.util;

import java.util.function.IntFunction;

// $VF: synthetic class
final class ByIdMap$$Lambda implements IntFunction {
   private final IntFunction arg$1;
   private final Object arg$2;

   private ByIdMap$$Lambda(IntFunction var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(int var1) {
      return ByIdMap.lambda$sparse$0(this.arg$1, this.arg$2, var1);
   }
}
