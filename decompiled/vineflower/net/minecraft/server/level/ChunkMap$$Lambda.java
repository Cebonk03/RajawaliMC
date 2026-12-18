package net.minecraft.server.level;

import java.util.function.Predicate;

// $VF: synthetic class
final class ChunkMap$$Lambda implements Predicate {
   private final int arg$1;

   private ChunkMap$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return ChunkMap.lambda$allChunksWithAtLeastStatus$2(this.arg$1, (ChunkHolder)var1);
   }
}
