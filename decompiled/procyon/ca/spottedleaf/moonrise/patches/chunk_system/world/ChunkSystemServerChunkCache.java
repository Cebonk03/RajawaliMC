// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.world;

import net.minecraft.world.level.chunk.LevelChunk;

public interface ChunkSystemServerChunkCache
{
    void moonrise$setFullChunk(final int p0, final int p1, final LevelChunk p2);
    
    LevelChunk moonrise$getFullChunkIfLoaded(final int p0, final int p1);
}
