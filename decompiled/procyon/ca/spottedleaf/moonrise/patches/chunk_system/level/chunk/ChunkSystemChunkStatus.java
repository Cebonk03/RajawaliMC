// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemChunkStatus
{
    boolean moonrise$isParallelCapable();
    
    void moonrise$setParallelCapable(final boolean p0);
    
    int moonrise$getWriteRadius();
    
    void moonrise$setWriteRadius(final int p0);
    
    ChunkStatus moonrise$getNextStatus();
    
    boolean moonrise$isEmptyLoadStatus();
    
    void moonrise$setEmptyLoadStatus(final boolean p0);
    
    boolean moonrise$isEmptyGenStatus();
    
    AtomicBoolean moonrise$getWarnedAboutNoImmediateComplete();
}
