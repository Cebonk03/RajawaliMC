// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;

public interface ChunkSystemLevel
{
    EntityLookup moonrise$getEntityLookup();
    
    void moonrise$setEntityLookup(final EntityLookup p0);
    
    LevelChunk moonrise$getFullChunkIfLoaded(final int p0, final int p1);
    
    ChunkAccess moonrise$getAnyChunkIfLoaded(final int p0, final int p1);
    
    ChunkAccess moonrise$getSpecificChunkIfLoaded(final int p0, final int p1, final ChunkStatus p2);
    
    void moonrise$midTickTasks();
    
    ChunkData moonrise$getChunkData(final long p0);
    
    ChunkData moonrise$getChunkData(final int p0, final int p1);
    
    ChunkData moonrise$requestChunkData(final long p0);
    
    ChunkData moonrise$releaseChunkData(final long p0);
    
    boolean moonrise$areChunksLoaded(final int p0, final int p1, final int p2, final int p3);
}
