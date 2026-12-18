package net.minecraft.world;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class Difficulty$$Lambda implements ToIntFunction {
   private Difficulty$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((Difficulty)var1).getId();
   }
}
