package net.minecraft.world.entity.animal.fish;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class TropicalFish$Pattern$$Lambda implements ToIntFunction {
   private TropicalFish$Pattern$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((TropicalFish.Pattern)var1).getPackedId();
   }
}
