package ca.spottedleaf.moonrise.patches.chunk_system.level.poi;

import ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

public interface ChunkSystemPoiManager extends ChunkSystemSectionStorage {
   ServerLevel moonrise$getWorld();

   void moonrise$onUnload(long var1);

   void moonrise$loadInPoiChunk(PoiChunk var1);

   void moonrise$checkConsistency(ChunkAccess var1);
}
