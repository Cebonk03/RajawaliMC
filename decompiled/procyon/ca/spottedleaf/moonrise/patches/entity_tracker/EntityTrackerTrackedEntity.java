// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.entity_tracker;

import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;

public interface EntityTrackerTrackedEntity
{
    void moonrise$tick(final NearbyPlayers.TrackedChunk p0);
    
    void moonrise$removeNonTickThreadPlayers();
    
    void moonrise$clearPlayers();
    
    boolean moonrise$hasPlayers();
}
