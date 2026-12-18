// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.poi;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage;

public interface ChunkSystemPoiManager extends ChunkSystemSectionStorage
{
    ServerLevel moonrise$getWorld();
    
    void moonrise$onUnload(final long p0);
    
    void moonrise$loadInPoiChunk(final PoiChunk p0);
    
    void moonrise$checkConsistency(final ChunkAccess p0);
}
