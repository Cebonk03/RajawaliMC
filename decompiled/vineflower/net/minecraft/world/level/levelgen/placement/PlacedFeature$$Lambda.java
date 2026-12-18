package net.minecraft.world.level.levelgen.placement;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

// $VF: synthetic class
final class PlacedFeature$$Lambda implements BiFunction {
   private PlacedFeature$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PlacedFeature((Holder<ConfiguredFeature<?, ?>>)var1, (List<PlacementModifier>)var2);
   }
}
