// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.common.list.ReferenceList;

public interface ChunkTickServerLevel
{
    ReferenceList<LevelChunk> moonrise$getPlayerTickingChunks();
    
    void moonrise$markChunkForPlayerTicking(final LevelChunk p0);
    
    void moonrise$removeChunkForPlayerTicking(final LevelChunk p0);
    
    void moonrise$addPlayerTickingRequest(final int p0, final int p1);
    
    void moonrise$removePlayerTickingRequest(final int p0, final int p1);
}
