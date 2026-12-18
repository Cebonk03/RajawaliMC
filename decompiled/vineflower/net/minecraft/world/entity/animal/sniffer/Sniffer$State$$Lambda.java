package net.minecraft.world.entity.animal.sniffer;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class Sniffer$State$$Lambda implements ToIntFunction {
   private Sniffer$State$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((Sniffer.State)var1).id();
   }
}
