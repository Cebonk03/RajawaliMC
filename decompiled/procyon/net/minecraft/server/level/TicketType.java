// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import org.bukkit.plugin.Plugin;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicLong;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;

public final class TicketType<T> implements ChunkSystemTicketType<T>
{
    private static final AtomicLong ID_GENERATOR;
    private final long id;
    private Comparator<T> identifierComparator;
    private volatile long[] counterTypes;
    public static final long NO_TIMEOUT = 0L;
    public static final int FLAG_PERSIST = 1;
    public static final int FLAG_LOADING = 2;
    public static final int FLAG_SIMULATION = 4;
    public static final int FLAG_KEEP_DIMENSION_ACTIVE = 8;
    public static final int FLAG_CAN_EXPIRE_IF_UNLOADED = 16;
    public static final TicketType PLAYER_SPAWN;
    public static final TicketType SPAWN_SEARCH;
    public static final TicketType DRAGON;
    public static final TicketType PLAYER_LOADING;
    public static final TicketType PLAYER_SIMULATION;
    public static final TicketType FORCED;
    public static final TicketType PORTAL;
    public static final TicketType ENDER_PEARL;
    public static final TicketType UNKNOWN;
    public static final TicketType PLUGIN;
    public static final TicketType POST_TELEPORT;
    public static final TicketType PLUGIN_TICKET;
    public static final TicketType FUTURE_AWAIT;
    public static final TicketType CHUNK_LOAD;
    public static final TicketType ENTITY_MOVEMENT;
    private long timeout;
    private final int flags;
    public static int PLUGIN_TYPE_TIMEOUT;
    
    @Override
    public final long moonrise$getId() {
        return this.id;
    }
    
    @Override
    public final Comparator<T> moonrise$getIdentifierComparator() {
        return this.identifierComparator;
    }
    
    @Override
    public final void moonrise$setIdentifierComparator(final Comparator<T> comparator) {
        this.identifierComparator = comparator;
    }
    
    @Override
    public final long[] moonrise$getCounterTypes() {
        final long[] types = this.counterTypes;
        if (types != null) {
            return types;
        }
        return this.counterTypes = PlatformHooks.get().getCounterTypesUncached(this);
    }
    
    @Override
    public final void moonrise$setTimeout(final long to) {
        this.timeout = to;
    }
    
    private static TicketType register(final String name, final long timeout, @Flags final int flags) {
        return Registry.register(BuiltInRegistries.TICKET_TYPE, name, new TicketType(timeout, flags));
    }
    
    public boolean persist() {
        return (this.flags & 0x1) != 0x0;
    }
    
    public boolean doesLoad() {
        return (this.flags & 0x2) != 0x0;
    }
    
    public boolean doesSimulate() {
        return (this.flags & 0x4) != 0x0;
    }
    
    public boolean shouldKeepDimensionActive() {
        return (this.flags & 0x8) != 0x0;
    }
    
    public boolean canExpireIfUnloaded() {
        return (this.flags & 0x10) != 0x0;
    }
    
    public TicketType(final long timeout, final int flags) {
        this.id = TicketType.ID_GENERATOR.getAndIncrement();
        this.timeout = timeout;
        this.flags = flags;
    }
    
    public int flags() {
        return this.flags;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        final TicketType that = (TicketType)obj;
        return this.timeout == that.timeout && this.flags == that.flags;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.timeout, this.flags);
    }
    
    @Override
    public String toString() {
        return "TicketType[timeout=" + this.timeout + ", flags=" + this.flags;
    }
    
    public long timeout() {
        return (this == TicketType.PLUGIN) ? TicketType.PLUGIN_TYPE_TIMEOUT : this.timeout;
    }
    
    public boolean hasTimeout() {
        return this.timeout() != 0L;
    }
    
    static {
        ID_GENERATOR = new AtomicLong();
        PLAYER_SPAWN = register("player_spawn", 20L, 2);
        SPAWN_SEARCH = register("spawn_search", 1L, 2);
        DRAGON = register("dragon", 0L, 6);
        PLAYER_LOADING = register("player_loading", 0L, 2);
        PLAYER_SIMULATION = register("player_simulation", 0L, 12);
        FORCED = register("forced", 0L, 15);
        PORTAL = register("portal", 300L, 15);
        ENDER_PEARL = register("ender_pearl", 40L, 14);
        UNKNOWN = register("unknown", 1L, 18);
        PLUGIN = register("plugin", 0L, 6);
        POST_TELEPORT = register("post_teleport", 5L, 6);
        (PLUGIN_TICKET = register("plugin_ticket", 0L, 6)).moonrise$setIdentifierComparator((p1, p2) -> p1.getName().compareTo(p2.getName()));
        FUTURE_AWAIT = register("future_await", 0L, 6);
        CHUNK_LOAD = register("chunk_load", 0L, 2);
        ENTITY_MOVEMENT = register("entity_movement", 200L, 6);
        TicketType.PLUGIN_TYPE_TIMEOUT = 600;
    }
    
    @Retention(RetentionPolicy.CLASS)
    @Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE, ElementType.METHOD, ElementType.TYPE_USE })
    public @interface Flags {
    }
}
