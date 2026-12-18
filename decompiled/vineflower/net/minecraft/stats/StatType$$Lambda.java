package net.minecraft.stats;

import java.util.function.Function;

// $VF: synthetic class
final class StatType$$Lambda implements Function {
   private final StatType arg$1;
   private final StatFormatter arg$2;

   private StatType$$Lambda(StatType var1, StatFormatter var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$get$0(this.arg$2, var1);
   }
}
