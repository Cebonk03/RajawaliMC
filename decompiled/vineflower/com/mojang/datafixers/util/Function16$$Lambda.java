package com.mojang.datafixers.util;

// $VF: synthetic class
final class Function16$$Lambda implements Function8 {
   private final Function16 arg$1;
   private final Object arg$2;
   private final Object arg$3;
   private final Object arg$4;
   private final Object arg$5;
   private final Object arg$6;
   private final Object arg$7;
   private final Object arg$8;
   private final Object arg$9;

   private Function16$$Lambda(Function16 var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
      this.arg$5 = var5;
      this.arg$6 = var6;
      this.arg$7 = var7;
      this.arg$8 = var8;
      this.arg$9 = var9;
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8) {
      return this.arg$1
         .lambda$curry8$14(
            this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, this.arg$7, this.arg$8, this.arg$9, var1, var2, var3, var4, var5, var6, var7, var8
         );
   }
}
