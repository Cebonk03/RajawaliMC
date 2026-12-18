package net.minecraft.world.scores;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class DisplaySlot$$Lambda implements ToIntFunction {
   private DisplaySlot$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((DisplaySlot)var1).id();
   }
}
