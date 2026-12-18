package gg.hoplite;

import com.mojang.datafixers.util.Function5;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

// $VF: synthetic class
final class HopliteWorldGenerationFunctions$ClearSpawnChunkGenerator$$Lambda implements Function5 {
   private HopliteWorldGenerationFunctions$ClearSpawnChunkGenerator$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new HopliteWorldGenerationFunctions.ClearSpawnChunkGenerator(
         (BiomeSource)var1, (Holder<NoiseGeneratorSettings>)var2, (DensityFunction)var3, (DensityFunction)var4, (Integer)var5
      );
   }
}
