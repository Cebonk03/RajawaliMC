package net.minecraft.world.level.chunk.storage;

import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.world.level.ChunkPos;

// $VF: synthetic class
final class SimpleRegionStorage$$Lambda implements ChunkScanAccess {
   private final SimpleRegionStorage arg$1;

   private SimpleRegionStorage$$Lambda(SimpleRegionStorage var1) {
      this.arg$1 = var1;
   }

   @Override
   public CompletableFuture scanChunk(ChunkPos var1, StreamTagVisitor var2) {
      return this.arg$1.lambda$chunkScanner$3(var1, var2);
   }
}
