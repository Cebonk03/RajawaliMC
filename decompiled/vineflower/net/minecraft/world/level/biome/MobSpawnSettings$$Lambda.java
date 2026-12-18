package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function3;
import java.util.Map;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

// $VF: synthetic class
final class MobSpawnSettings$$Lambda implements Function3 {
   private MobSpawnSettings$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new MobSpawnSettings(
         (Float)var1, (Map<MobCategory, WeightedList<MobSpawnSettings.SpawnerData>>)var2, (Map<EntityType<?>, MobSpawnSettings.MobSpawnCost>)var3
      );
   }
}
