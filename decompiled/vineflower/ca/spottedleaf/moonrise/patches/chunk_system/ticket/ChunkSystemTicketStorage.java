package ca.spottedleaf.moonrise.patches.chunk_system.ticket;

import net.minecraft.server.level.ChunkMap;

public interface ChunkSystemTicketStorage {
   ChunkMap moonrise$getChunkMap();

   void moonrise$setChunkMap(ChunkMap var1);
}
