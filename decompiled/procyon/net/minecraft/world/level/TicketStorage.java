// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.logging.LogUtils;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.bukkit.plugin.Plugin;
import java.util.function.Predicate;
import java.util.PrimitiveIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.server.level.ChunkHolder;
import java.util.Objects;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.TicketType;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2LongChainedHashTable;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import java.util.Collection;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.function.BiConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ChunkMap;
import java.util.List;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.server.level.Ticket;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketStorage;
import net.minecraft.world.level.saveddata.SavedData;

public class TicketStorage extends SavedData implements ChunkSystemTicketStorage
{
    private static final int INITIAL_TICKET_LIST_CAPACITY = 4;
    private static final Logger LOGGER;
    private static final Codec<Pair<ChunkPos, Ticket>> TICKET_ENTRY;
    public static final Codec<TicketStorage> CODEC;
    public static final SavedDataType<TicketStorage> TYPE;
    private final Long2ObjectOpenHashMap<List<Ticket>> deactivatedTickets;
    private ChunkUpdated loadingChunkUpdatedListener;
    private ChunkUpdated simulationChunkUpdatedListener;
    private ChunkMap chunkMap;
    
    @Override
    public final ChunkMap moonrise$getChunkMap() {
        return this.chunkMap;
    }
    
    @Override
    public final void moonrise$setChunkMap(final ChunkMap chunkMap) {
        this.chunkMap = chunkMap;
    }
    
    private TicketStorage(final Long2ObjectOpenHashMap<List<Ticket>> tickets, final Long2ObjectOpenHashMap<List<Ticket>> deactivatedTickets) {
        this.deactivatedTickets = deactivatedTickets;
    }
    
    public TicketStorage() {
        this(new Long2ObjectOpenHashMap<List<Ticket>>(4), new Long2ObjectOpenHashMap<List<Ticket>>());
    }
    
    private static TicketStorage fromPacked(final List<Pair<ChunkPos, Ticket>> packed) {
        final Long2ObjectOpenHashMap<List<Ticket>> map = new Long2ObjectOpenHashMap<List<Ticket>>();
        for (final Pair<ChunkPos, Ticket> pair : packed) {
            final ChunkPos chunkPos = pair.getFirst();
            final List<Ticket> list = map.computeIfAbsent(chunkPos.toLong(), l -> new ObjectArrayList(4));
            list.add(pair.getSecond());
        }
        return new TicketStorage(new Long2ObjectOpenHashMap<List<Ticket>>(4), map);
    }
    
    private List<Pair<ChunkPos, Ticket>> packTickets() {
        final List<Pair<ChunkPos, Ticket>> list = new ArrayList<Pair<ChunkPos, Ticket>>();
        this.forEachTicket((chunkPos, ticket) -> {
            if (ticket.getType().persist()) {
                list.add(new Pair(chunkPos, ticket));
            }
            return;
        });
        return list;
    }
    
    private void redirectRegularTickets(final BiConsumer<ChunkPos, Ticket> consumer, final Long2ObjectOpenHashMap<List<Ticket>> ticketsParam) {
        if (ticketsParam != null) {
            throw new IllegalStateException("Bad injection point");
        }
        final Long2ObjectOpenHashMap<Collection<Ticket>> tickets = this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getTicketsCopy();
        final Iterator<Long2ObjectMap.Entry<Collection<Ticket>>> iterator = tickets.long2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            final Long2ObjectMap.Entry<Collection<Ticket>> entry = iterator.next();
            final long pos = entry.getLongKey();
            final Collection<Ticket> chunkTickets = entry.getValue();
            final ChunkPos chunkPos = new ChunkPos(pos);
            for (final Ticket ticket : chunkTickets) {
                consumer.accept(chunkPos, ticket);
            }
        }
    }
    
    private void forEachTicket(final BiConsumer<ChunkPos, Ticket> action) {
        this.redirectRegularTickets(action, null);
        forEachTicket(action, this.deactivatedTickets);
    }
    
    private static void forEachTicket(final BiConsumer<ChunkPos, Ticket> action, final Long2ObjectOpenHashMap<List<Ticket>> tickets) {
        for (final Long2ObjectMap.Entry<List<Ticket>> entry : Long2ObjectMaps.fastIterable(tickets)) {
            final ChunkPos chunkPos = new ChunkPos(entry.getLongKey());
            for (final Ticket ticket : entry.getValue()) {
                action.accept(chunkPos, ticket);
            }
        }
    }
    
    public void activateAllDeactivatedTickets() {
        for (final Long2ObjectMap.Entry<List<Ticket>> entry : Long2ObjectMaps.fastIterable(this.deactivatedTickets)) {
            for (final Ticket ticket : entry.getValue()) {
                this.addTicket(entry.getLongKey(), ticket);
            }
        }
        this.deactivatedTickets.clear();
    }
    
    public void setLoadingChunkUpdatedListener(final ChunkUpdated loadingChunkUpdatedListener) {
    }
    
    public void setSimulationChunkUpdatedListener(final ChunkUpdated simulationChunkUpdatedListener) {
    }
    
    public boolean hasTickets() {
        return this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.hasTickets();
    }
    
    public boolean shouldKeepDimensionActive() {
        final ConcurrentLong2LongChainedHashTable ticketCounters = this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getTicketCounters(1L);
        return ticketCounters != null && !ticketCounters.isEmpty();
    }
    
    public List<Ticket> getTickets(final long chunkPos) {
        return this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getTicketsAt(CoordinateUtils.getChunkX(chunkPos), CoordinateUtils.getChunkZ(chunkPos));
    }
    
    private List<Ticket> getOrCreateTickets(final long chunkPos) {
        throw new UnsupportedOperationException();
    }
    
    public void addTicketWithRadius(final TicketType ticketType, final ChunkPos chunkPos, final int radius) {
        final Ticket ticket = new Ticket(ticketType, ChunkLevel.byStatus(FullChunkStatus.FULL) - radius);
        this.addTicket(chunkPos.toLong(), ticket);
    }
    
    public void addTicket(final Ticket ticket, final ChunkPos chunkPos) {
        this.addTicket(chunkPos.toLong(), ticket);
    }
    
    public boolean addTicket(final long chunkPos, final Ticket ticket) {
        final boolean ret = this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAtLevel(ticket.getType(), chunkPos, ticket.getTicketLevel(), ticket.moonrise$getIdentifier());
        this.setDirty();
        return ret;
    }
    
    private static boolean isTicketSameTypeAndLevel(final Ticket first, final Ticket second) {
        return second.getType() == first.getType() && second.getTicketLevel() == first.getTicketLevel() && Objects.equals(second.getIdentifier(), first.getIdentifier());
    }
    
    public int getTicketLevelAt(final long chunkPos, final boolean requireSimulation) {
        return getTicketLevelAt(this.getTickets(chunkPos), requireSimulation);
    }
    
    private static int getTicketLevelAt(final List<Ticket> tickets, final boolean requireSimulation) {
        final Ticket lowestTicket = getLowestTicket(tickets, requireSimulation);
        return (lowestTicket == null) ? (ChunkLevel.MAX_LEVEL + 1) : lowestTicket.getTicketLevel();
    }
    
    private static Ticket getLowestTicket(final List<Ticket> tickets, final boolean requireSimulation) {
        if (tickets == null) {
            return null;
        }
        Ticket ticket = null;
        for (final Ticket ticket2 : tickets) {
            if (ticket == null || ticket2.getTicketLevel() < ticket.getTicketLevel()) {
                if (requireSimulation && ticket2.getType().doesSimulate()) {
                    ticket = ticket2;
                }
                else {
                    if (requireSimulation || !ticket2.getType().doesLoad()) {
                        continue;
                    }
                    ticket = ticket2;
                }
            }
        }
        return ticket;
    }
    
    public void removeTicketWithRadius(final TicketType ticketType, final ChunkPos chunkPos, final int radius) {
        final Ticket ticket = new Ticket(ticketType, ChunkLevel.byStatus(FullChunkStatus.FULL) - radius);
        this.removeTicket(chunkPos.toLong(), ticket);
    }
    
    public void removeTicket(final Ticket ticket, final ChunkPos chunkPos) {
        this.removeTicket(chunkPos.toLong(), ticket);
    }
    
    public boolean removeTicket(final long chunkPos, final Ticket ticket) {
        final boolean ret = this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(ticket.getType(), chunkPos, ticket.getTicketLevel(), ticket.moonrise$getIdentifier());
        if (ret) {
            this.setDirty();
        }
        return ret;
    }
    
    private void updateForcedChunks() {
        throw new UnsupportedOperationException();
    }
    
    public String getTicketDebugString(final long chunkPos, final boolean requireSimulation) {
        final List<Ticket> tickets = this.getTickets(chunkPos);
        final Ticket lowestTicket = getLowestTicket(tickets, requireSimulation);
        return (lowestTicket == null) ? "no_ticket" : lowestTicket.toString();
    }
    
    public void purgeStaleTickets(final ChunkMap map) {
        this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.tick();
        this.setDirty();
    }
    
    private boolean canTicketExpire(final ChunkMap map, final Ticket ticket, final long chunkPos) {
        if (!ticket.getType().hasTimeout()) {
            return false;
        }
        if (ticket.getType().canExpireIfUnloaded()) {
            return true;
        }
        final ChunkHolder updatingChunkIfPresent = map.getUpdatingChunkIfPresent(chunkPos);
        return updatingChunkIfPresent == null || updatingChunkIfPresent.isReadyForSaving();
    }
    
    public void deactivateTicketsOnClosing() {
    }
    
    public void removeTicketIf(final TicketPredicate predicate, final Long2ObjectOpenHashMap<List<Ticket>> tickets) {
        throw new UnsupportedOperationException();
    }
    
    public void replaceTicketLevelOfType(final int level, final TicketType ticketType) {
        throw new UnsupportedOperationException();
    }
    
    public boolean updateChunkForced(final ChunkPos chunkPos, final boolean add) {
        final Ticket ticket = new Ticket(TicketType.FORCED, ChunkMap.FORCED_TICKET_LEVEL);
        return add ? this.addTicket(chunkPos.toLong(), ticket) : this.removeTicket(chunkPos.toLong(), ticket);
    }
    
    public LongSet getForceLoadedChunks() {
        final ConcurrentLong2LongChainedHashTable forced = this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getTicketCounters(0L);
        if (forced == null) {
            return new LongLinkedOpenHashSet();
        }
        final LongLinkedOpenHashSet ret = new LongLinkedOpenHashSet(forced.size(), forced.getLoadFactor());
        final PrimitiveIterator.OfLong iterator = forced.keyIterator();
        while (iterator.hasNext()) {
            ret.add(iterator.nextLong());
        }
        return ret;
    }
    
    private LongSet getAllChunksWithTicketThat(final Predicate<Ticket> predicate) {
        throw new UnsupportedOperationException();
    }
    
    public boolean addPluginRegionTicket(final ChunkPos pos, final Plugin value) {
        return this.addTicket(pos.toLong(), new Ticket(TicketType.PLUGIN_TICKET, ChunkMap.FORCED_TICKET_LEVEL, value));
    }
    
    public boolean removePluginRegionTicket(final ChunkPos pos, final Plugin value) {
        return this.removeTicket(pos.toLong(), new Ticket(TicketType.PLUGIN_TICKET, ChunkMap.FORCED_TICKET_LEVEL, value));
    }
    
    public void removeAllPluginRegionTickets(final TicketType ticketType, final int ticketLevel, final Plugin ticketIdentifier) {
        this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.removeAllTicketsFor(ticketType, ticketLevel, ticketIdentifier);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        TICKET_ENTRY = Codec.mapPair(ChunkPos.CODEC.fieldOf("chunk_pos"), Ticket.CODEC).codec();
        CODEC = RecordCodecBuilder.create(instance -> instance.group(TicketStorage.TICKET_ENTRY.listOf().optionalFieldOf("tickets", List.of()).forGetter(TicketStorage::packTickets)).apply(instance, TicketStorage::fromPacked));
        TYPE = new SavedDataType<TicketStorage>("chunks", TicketStorage::new, TicketStorage.CODEC, DataFixTypes.SAVED_DATA_FORCED_CHUNKS);
    }
    
    public interface TicketPredicate
    {
        boolean test(final Ticket p0, final long p1);
    }
    
    @FunctionalInterface
    public interface ChunkUpdated
    {
        void update(final long p0, final int p1, final boolean p2);
    }
}
