package net.minecraft.world.level.levelgen.flat;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class FlatLevelGeneratorSettings$$Lambda implements ToIntFunction {
   private FlatLevelGeneratorSettings$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((FlatLayerInfo)var1).getHeight();
   }
}
