package net.minecraft.world.entity;

import java.util.function.Predicate;

// $VF: synthetic class
final class EntitySelector$$Lambda implements Predicate {
   private final double arg$1;
   private final double arg$2;
   private final double arg$3;
   private final double arg$4;

   private EntitySelector$$Lambda(double var1, double var3, double var5, double var7) {
      this.arg$1 = var1;
      this.arg$2 = var3;
      this.arg$3 = var5;
      this.arg$4 = var7;
   }

   @Override
   public boolean test(Object var1) {
      return EntitySelector.lambda$withinDistance$8(this.arg$1, this.arg$2, this.arg$3, this.arg$4, (Entity)var1);
   }
}
