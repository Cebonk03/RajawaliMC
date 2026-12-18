package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;

// $VF: synthetic class
final class SpawnPlacements$$Lambda implements SpawnPlacements.SpawnPredicate {
   private SpawnPlacements$$Lambda() {
   }

   @Override
   public boolean test(EntityType var1, ServerLevelAccessor var2, EntitySpawnReason var3, BlockPos var4, RandomSource var5) {
      return Monster.checkMonsterSpawnRules(var1, var2, var3, var4, var5);
   }
}
