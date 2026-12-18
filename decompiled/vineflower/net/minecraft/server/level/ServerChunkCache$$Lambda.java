package net.minecraft.server.level;

import java.util.function.Consumer;
import net.minecraft.world.level.NaturalSpawner;

// $VF: synthetic class
final class ServerChunkCache$$Lambda implements NaturalSpawner.ChunkGetter {
   private final ServerChunkCache arg$1;

   private ServerChunkCache$$Lambda(ServerChunkCache var1) {
      this.arg$1 = var1;
   }

   @Override
   public void query(long var1, Consumer var3) {
      this.arg$1.getFullChunk(var1, var3);
   }
}
