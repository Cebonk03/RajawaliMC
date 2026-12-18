package net.minecraft.server.level;

import java.util.function.Predicate;

// $VF: synthetic class
final class ChunkLoadCounter$$Lambda implements Predicate {
   private ChunkLoadCounter$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return ChunkLoadCounter.lambda$pendingChunks$2((ChunkHolder)var1);
   }
}
