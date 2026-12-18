// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;

public final class ChunkData
{
    private int referenceCount;
    public NearbyPlayers.TrackedChunk nearbyPlayers;
    
    public ChunkData() {
        this.referenceCount = 0;
    }
    
    public int increaseRef() {
        return ++this.referenceCount;
    }
    
    public int decreaseRef() {
        return --this.referenceCount;
    }
}
