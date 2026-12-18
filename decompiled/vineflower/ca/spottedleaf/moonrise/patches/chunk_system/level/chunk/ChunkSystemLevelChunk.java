package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;

public interface ChunkSystemLevelChunk {
   boolean moonrise$isPostProcessingDone();

   NewChunkHolder moonrise$getChunkHolder();

   void moonrise$setChunkHolder(NewChunkHolder var1);
}
