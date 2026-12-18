package com.mojang.datafixers.util;

// $VF: synthetic class
final class Function6$$Lambda implements Function3 {
   private final Function6 arg$1;
   private final Object arg$2;
   private final Object arg$3;
   private final Object arg$4;

   private Function6$$Lambda(Function6 var1, Object var2, Object var3, Object var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return this.arg$1.lambda$curry3$4(this.arg$2, this.arg$3, this.arg$4, var1, var2, var3);
   }
}
