// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.ticket;

import net.minecraft.server.level.TicketType;
import java.util.Comparator;

public interface ChunkSystemTicketType<T>
{
    public static final long COUNTER_TYPE_FORCED = 0L;
    public static final long COUNTER_TYPE_KEEP_DIMENSION_ACTIVE = 1L;
    public static final long COUNTER_TYPER_NATURAL_SPAWNING_FORCED = 2L;
    
    default <T> TicketType create(final String name, final Comparator<T> identifierComparator) {
        return create(name, identifierComparator, 0L);
    }
    
    default <T> TicketType create(final String name, final Comparator<T> identifierComparator, final long timeout) {
        return create(name, identifierComparator, timeout, 6);
    }
    
    default <T> TicketType create(final String name, final Comparator<T> identifierComparator, final long timeout, final int flags) {
        final TicketType ret = new TicketType(timeout, flags);
        ret.moonrise$setIdentifierComparator(identifierComparator);
        return ret;
    }
    
    long moonrise$getId();
    
    Comparator<T> moonrise$getIdentifierComparator();
    
    void moonrise$setIdentifierComparator(final Comparator<T> p0);
    
    long[] moonrise$getCounterTypes();
    
    void moonrise$setTimeout(final long p0);
}
