// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;

public interface ChunkTickDistanceManager
{
    void moonrise$addPlayer(final ServerPlayer p0, final SectionPos p1);
    
    void moonrise$removePlayer(final ServerPlayer p0, final SectionPos p1);
    
    void moonrise$updatePlayer(final ServerPlayer p0, final SectionPos p1, final SectionPos p2, final boolean p3, final boolean p4);
    
    boolean moonrise$hasAnyNearbyNarrow(final int p0, final int p1);
}
