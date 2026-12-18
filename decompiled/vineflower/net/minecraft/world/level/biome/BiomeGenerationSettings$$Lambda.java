package net.minecraft.world.level.biome;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

// $VF: synthetic class
final class BiomeGenerationSettings$$Lambda implements BiFunction {
   private BiomeGenerationSettings$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BiomeGenerationSettings((HolderSet<ConfiguredWorldCarver<?>>)var1, (List<HolderSet<PlacedFeature>>)var2);
   }
}
