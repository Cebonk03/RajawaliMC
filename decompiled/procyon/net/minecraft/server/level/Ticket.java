// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import com.mojang.serialization.MapCodec;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicket;

public class Ticket<T> implements Comparable<Ticket>, ChunkSystemTicket<T>
{
    public static final MapCodec<Ticket> CODEC;
    private final TicketType type;
    private final int ticketLevel;
    private long ticksLeft;
    private T identifier;
    
    public Object getIdentifier() {
        return this.identifier;
    }
    
    @Override
    public final long moonrise$getRemoveDelay() {
        return this.ticksLeft;
    }
    
    @Override
    public final void moonrise$setRemoveDelay(final long removeDelay) {
        this.ticksLeft = removeDelay;
    }
    
    @Override
    public final T moonrise$getIdentifier() {
        return this.identifier;
    }
    
    @Override
    public final void moonrise$setIdentifier(final T identifier) {
        if (identifier == null != (this.type.moonrise$getIdentifierComparator() == null)) {
            throw new IllegalStateException("Nullability of identifier should match nullability of comparator");
        }
        this.identifier = identifier;
    }
    
    @Override
    public final int compareTo(final Ticket ticket) {
        final int levelCompare = Integer.compare(this.ticketLevel, ticket.ticketLevel);
        if (levelCompare != 0) {
            return levelCompare;
        }
        final int typeCompare = Long.compare(this.type.moonrise$getId(), ticket.type.moonrise$getId());
        if (typeCompare != 0) {
            return typeCompare;
        }
        final Comparator<T> comparator = this.type.moonrise$getIdentifierComparator();
        return (comparator == null) ? 0 : comparator.compare(this.identifier, ticket.identifier);
    }
    
    public Ticket(final TicketType type, final int ticketLevel) {
        this(type, ticketLevel, null);
    }
    
    public Ticket(final TicketType type, final int ticketLevel, final Object identifier) {
        this(type, ticketLevel, type.timeout(), identifier);
    }
    
    public Ticket(final TicketType type, final int ticketLevel, final long ticksLeft) {
        this(type, ticketLevel, ticksLeft, null);
    }
    
    private Ticket(final TicketType type, final int ticketLevel, final long ticksLeft, final Object identifier) {
        this.identifier = (T)identifier;
        this.type = type;
        this.ticketLevel = ticketLevel;
        this.ticksLeft = ticksLeft;
    }
    
    @Override
    public String toString() {
        return "Ticket[" + String.valueOf(this.type) + " " + this.ticketLevel + " (" + String.valueOf(this.identifier) + ")] to die in " + this.ticksLeft;
    }
    
    public TicketType getType() {
        return this.type;
    }
    
    public int getTicketLevel() {
        return this.ticketLevel;
    }
    
    public void resetTicksLeft() {
        this.ticksLeft = this.type.timeout();
    }
    
    public void decreaseTicksLeft() {
        if (this.type.hasTimeout()) {
            --this.ticksLeft;
        }
    }
    
    public boolean isTimedOut() {
        return this.type.hasTimeout() && this.ticksLeft < 0L;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.TICKET_TYPE.byNameCodec().fieldOf("type").forGetter(Ticket::getType), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("level").forGetter(Ticket::getTicketLevel), Codec.LONG.optionalFieldOf("ticks_left", 0L).forGetter(ticket -> ticket.ticksLeft)).apply(instance, (type, level, ticks) -> new Ticket(type, level, (long)ticks)));
    }
}
