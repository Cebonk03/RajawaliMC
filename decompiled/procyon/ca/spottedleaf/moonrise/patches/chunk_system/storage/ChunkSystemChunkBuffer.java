// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.storage;

import java.io.IOException;
import net.minecraft.world.level.chunk.storage.RegionFile;

public interface ChunkSystemChunkBuffer
{
    boolean moonrise$getWriteOnClose();
    
    void moonrise$setWriteOnClose(final boolean p0);
    
    void moonrise$write(final RegionFile p0) throws IOException;
}
