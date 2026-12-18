package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

// $VF: synthetic class
final class WeightedPlacedFeature$$Lambda implements BiFunction {
   private WeightedPlacedFeature$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WeightedPlacedFeature((Holder<PlacedFeature>)var1, (Float)var2);
   }
}
