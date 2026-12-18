// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.entity_tracker;

import net.minecraft.server.level.ChunkMap;

public interface EntityTrackerEntity
{
    ChunkMap.TrackedEntity moonrise$getTrackedEntity();
    
    void moonrise$setTrackedEntity(final ChunkMap.TrackedEntity p0);
}
