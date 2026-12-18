package ca.spottedleaf.moonrise.patches.chunk_system.world;

import net.minecraft.world.level.chunk.LevelChunk;

public interface ChunkSystemServerChunkCache {
   void moonrise$setFullChunk(int var1, int var2, LevelChunk var3);

   LevelChunk moonrise$getFullChunkIfLoaded(int var1, int var2);
}
