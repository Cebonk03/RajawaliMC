package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

// $VF: synthetic class
final class SpawnPlacementTypes$$Lambda implements SpawnPlacementType {
   private SpawnPlacementTypes$$Lambda() {
   }

   @Override
   public boolean isSpawnPositionOk(LevelReader var1, BlockPos var2, EntityType var3) {
      return SpawnPlacementTypes.lambda$static$2(var1, var2, var3);
   }
}
