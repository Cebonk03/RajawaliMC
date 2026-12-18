// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.ticket;

import net.minecraft.server.level.Ticket;

public interface ChunkSystemTicket<T> extends Comparable<Ticket>
{
    long moonrise$getRemoveDelay();
    
    void moonrise$setRemoveDelay(final long p0);
    
    T moonrise$getIdentifier();
    
    void moonrise$setIdentifier(final T p0);
}
