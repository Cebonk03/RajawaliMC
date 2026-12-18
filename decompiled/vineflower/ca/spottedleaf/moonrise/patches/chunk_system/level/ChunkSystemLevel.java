package ca.spottedleaf.moonrise.patches.chunk_system.level;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemLevel {
   EntityLookup moonrise$getEntityLookup();

   void moonrise$setEntityLookup(EntityLookup var1);

   LevelChunk moonrise$getFullChunkIfLoaded(int var1, int var2);

   ChunkAccess moonrise$getAnyChunkIfLoaded(int var1, int var2);

   ChunkAccess moonrise$getSpecificChunkIfLoaded(int var1, int var2, ChunkStatus var3);

   void moonrise$midTickTasks();

   ChunkData moonrise$getChunkData(long var1);

   ChunkData moonrise$getChunkData(int var1, int var2);

   ChunkData moonrise$requestChunkData(long var1);

   ChunkData moonrise$releaseChunkData(long var1);

   boolean moonrise$areChunksLoaded(int var1, int var2, int var3, int var4);
}
