package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

import ca.spottedleaf.moonrise.common.list.ReferenceList;
import net.minecraft.world.level.chunk.LevelChunk;

public interface ChunkTickServerLevel {
   ReferenceList<LevelChunk> moonrise$getPlayerTickingChunks();

   void moonrise$markChunkForPlayerTicking(LevelChunk var1);

   void moonrise$removeChunkForPlayerTicking(LevelChunk var1);

   void moonrise$addPlayerTickingRequest(int var1, int var2);

   void moonrise$removePlayerTickingRequest(int var1, int var2);
}
