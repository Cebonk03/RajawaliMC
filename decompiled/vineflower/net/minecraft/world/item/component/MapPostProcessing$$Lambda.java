package net.minecraft.world.item.component;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class MapPostProcessing$$Lambda implements ToIntFunction {
   private MapPostProcessing$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((MapPostProcessing)var1).id();
   }
}
