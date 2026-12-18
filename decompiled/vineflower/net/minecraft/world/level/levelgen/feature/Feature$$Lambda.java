package net.minecraft.world.level.levelgen.feature;

import java.util.function.Function;

// $VF: synthetic class
final class Feature$$Lambda implements Function {
   private Feature$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ConfiguredFeature)var1).config();
   }
}
