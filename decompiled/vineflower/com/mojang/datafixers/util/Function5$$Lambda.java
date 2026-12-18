package com.mojang.datafixers.util;

// $VF: synthetic class
final class Function5$$Lambda implements Function3 {
   private final Function5 arg$1;
   private final Object arg$2;
   private final Object arg$3;

   private Function5$$Lambda(Function5 var1, Object var2, Object var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return this.arg$1.lambda$curry2$2(this.arg$2, this.arg$3, var1, var2, var3);
   }
}
