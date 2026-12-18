package net.minecraft.world.level.levelgen.structure;

import java.util.function.BiFunction;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.biome.MobSpawnSettings;

// $VF: synthetic class
final class StructureSpawnOverride$$Lambda implements BiFunction {
   private StructureSpawnOverride$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StructureSpawnOverride((StructureSpawnOverride.BoundingBoxType)var1, (WeightedList<MobSpawnSettings.SpawnerData>)var2);
   }
}
