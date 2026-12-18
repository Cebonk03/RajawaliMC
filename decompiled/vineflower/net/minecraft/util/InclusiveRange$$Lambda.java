package net.minecraft.util;

import java.util.function.Function;

// $VF: synthetic class
final class InclusiveRange$$Lambda implements Function {
   private final Comparable arg$1;
   private final Comparable arg$2;

   private InclusiveRange$$Lambda(Comparable var1, Comparable var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return InclusiveRange.lambda$codec$2(this.arg$1, this.arg$2, (InclusiveRange)var1);
   }
}
