package net.minecraft.stats;

import java.util.function.Function;

// $VF: synthetic class
final class Stat$$Lambda implements Function {
   private Stat$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((StatType)var1).streamCodec();
   }
}
