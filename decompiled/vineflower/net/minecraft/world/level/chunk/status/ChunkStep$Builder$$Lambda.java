package net.minecraft.world.level.chunk.status;

import java.util.concurrent.CompletableFuture;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;

// $VF: synthetic class
final class ChunkStep$Builder$$Lambda implements ChunkStatusTask {
   private ChunkStep$Builder$$Lambda() {
   }

   @Override
   public CompletableFuture doWork(WorldGenContext var1, ChunkStep var2, StaticCache2D var3, ChunkAccess var4) {
      return ChunkStatusTasks.passThrough(var1, var2, var3, var4);
   }
}
