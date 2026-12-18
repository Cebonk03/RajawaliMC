/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.ticket;

import java.util.Comparator;
import net.minecraft.server.level.TicketType;

public interface ChunkSystemTicketType<T> {
    public static final long COUNTER_TYPE_FORCED = 0L;
    public static final long COUNTER_TYPE_KEEP_DIMENSION_ACTIVE = 1L;
    public static final long COUNTER_TYPER_NATURAL_SPAWNING_FORCED = 2L;

    public static <T> TicketType create(String name, Comparator<T> identifierComparator) {
        return ChunkSystemTicketType.create(name, identifierComparator, 0L);
    }

    public static <T> TicketType create(String name, Comparator<T> identifierComparator, long timeout) {
        return ChunkSystemTicketType.create(name, identifierComparator, timeout, 6);
    }

    public static <T> TicketType create(String name, Comparator<T> identifierComparator, long timeout, int flags) {
        TicketType ret = new TicketType(timeout, flags);
        ((ChunkSystemTicketType)ret).moonrise$setIdentifierComparator(identifierComparator);
        return ret;
    }

    public long moonrise$getId();

    public Comparator<T> moonrise$getIdentifierComparator();

    public void moonrise$setIdentifierComparator(Comparator<T> var1);

    public long[] moonrise$getCounterTypes();

    public void moonrise$setTimeout(long var1);
}

