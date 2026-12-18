// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import java.util.Comparator;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.GenericDataLoadTask;
import java.util.Objects;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.util.concurrent.atomic.AtomicReference;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkLoadTask;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.atomic.AtomicBoolean;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.concurrentutil.util.Priority;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicket;
import net.minecraft.world.level.ChunkPos;
import com.google.common.collect.ImmutableList;
import java.util.Collections;
import org.bukkit.plugin.Plugin;
import java.util.PrimitiveIterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Collection;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import java.text.DecimalFormat;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.io.IOException;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import java.util.concurrent.TimeUnit;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.server.level.ChunkHolder;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkProgressionTask;
import java.util.List;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2LongChainedHashTable;
import it.unimi.dsi.fastutil.objects.ObjectRBTreeSet;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import java.util.ArrayDeque;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.queue.ChunkUnloadQueue;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import ca.spottedleaf.moonrise.patches.chunk_system.util.stream.TicketSet;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import net.minecraft.server.level.TicketType;
import org.slf4j.Logger;

public final class ChunkHolderManager
{
    private static final Logger LOGGER;
    public static final int FULL_LOADED_TICKET_LEVEL = 33;
    public static final int BLOCK_TICKING_TICKET_LEVEL = 32;
    public static final int ENTITY_TICKING_TICKET_LEVEL = 31;
    public static final int MAX_TICKET_LEVEL;
    public static final TicketType UNLOAD_COOLDOWN;
    private static final long NO_TIMEOUT_MARKER = Long.MIN_VALUE;
    public final ReentrantAreaLock ticketLockArea;
    private final ConcurrentLong2ReferenceChainedHashTable<TicketSet> tickets;
    private final ConcurrentLong2ReferenceChainedHashTable<Long2IntOpenHashMap> sectionToChunkToExpireCount;
    final ChunkUnloadQueue unloadQueue;
    private final ConcurrentLong2ReferenceChainedHashTable<NewChunkHolder> chunkHolders;
    private final ServerLevel world;
    private final ChunkTaskScheduler taskScheduler;
    private long currentTick;
    private final ArrayDeque<NewChunkHolder> pendingFullLoadUpdate;
    private final MultiThreadedQueue<NewChunkHolder> offThreadPendingFullLoadUpdate;
    private final ObjectRBTreeSet<NewChunkHolder> autoSaveQueue;
    private final ConcurrentLong2ReferenceChainedHashTable<ConcurrentLong2LongChainedHashTable> ticketCounters;
    private final ThreadedTicketLevelPropagator ticketLevelPropagator;
    private static final ThreadLocal<List<ChunkProgressionTask>> CURRENT_TICKET_UPDATE_SCHEDULING;
    
    public ChunkHolderManager(final ServerLevel world, final ChunkTaskScheduler taskScheduler) {
        this.tickets = new ConcurrentLong2ReferenceChainedHashTable<TicketSet>();
        this.sectionToChunkToExpireCount = new ConcurrentLong2ReferenceChainedHashTable<Long2IntOpenHashMap>();
        this.chunkHolders = ConcurrentLong2ReferenceChainedHashTable.createWithCapacity(16384, 0.25f);
        this.pendingFullLoadUpdate = new ArrayDeque<NewChunkHolder>();
        this.offThreadPendingFullLoadUpdate = new MultiThreadedQueue<NewChunkHolder>();
        this.autoSaveQueue = new ObjectRBTreeSet<NewChunkHolder>((c1, c2) -> {
            if (c1 == c2) {
                return 0;
            }
            else {
                final int saveTickCompare = Long.compare(c1.lastAutoSave, c2.lastAutoSave);
                if (saveTickCompare != 0) {
                    return saveTickCompare;
                }
                else {
                    final long coord1 = CoordinateUtils.getChunkKey(c1.chunkX, c1.chunkZ);
                    final long coord2 = CoordinateUtils.getChunkKey(c2.chunkX, c2.chunkZ);
                    if (coord1 == coord2) {
                        throw new IllegalStateException("Duplicate chunkholder in auto save queue");
                    }
                    else {
                        return Long.compare(coord1, coord2);
                    }
                }
            }
        });
        this.ticketCounters = new ConcurrentLong2ReferenceChainedHashTable<ConcurrentLong2LongChainedHashTable>();
        this.ticketLevelPropagator = new ThreadedTicketLevelPropagator() {
            @Override
            protected void processLevelUpdates(final Long2ByteLinkedOpenHashMap updates) {
                final Iterator<Long2ByteMap.Entry> iterator = updates.long2ByteEntrySet().fastIterator();
                while (iterator.hasNext()) {
                    final Long2ByteMap.Entry entry = iterator.next();
                    final long key = entry.getLongKey();
                    final int newLevel = ChunkHolderManager.convertBetweenTicketLevels(entry.getByteValue());
                    NewChunkHolder current = ChunkHolderManager.this.chunkHolders.get(key);
                    if (current == null && newLevel > ChunkHolderManager.MAX_TICKET_LEVEL) {
                        iterator.remove();
                    }
                    else {
                        final int currentLevel = (current == null) ? (ChunkHolderManager.MAX_TICKET_LEVEL + 1) : current.getCurrentTicketLevel();
                        if (currentLevel == newLevel) {
                            iterator.remove();
                        }
                        else if (current == null) {
                            current = ChunkHolderManager.this.createChunkHolder(key);
                            ChunkHolderManager.this.chunkHolders.put(key, current);
                            current.updateTicketLevel(newLevel);
                        }
                        else {
                            current.updateTicketLevel(newLevel);
                        }
                    }
                }
            }
            
            @Override
            protected void processSchedulingUpdates(final Long2ByteLinkedOpenHashMap updates, final List<ChunkProgressionTask> scheduledTasks, final List<NewChunkHolder> changedFullStatus) {
                final List<ChunkProgressionTask> prev = ChunkHolderManager.CURRENT_TICKET_UPDATE_SCHEDULING.get();
                ChunkHolderManager.CURRENT_TICKET_UPDATE_SCHEDULING.set(scheduledTasks);
                try {
                    final LongIterator iterator = updates.keySet().iterator();
                    while (iterator.hasNext()) {
                        final long key = iterator.nextLong();
                        final NewChunkHolder current = ChunkHolderManager.this.chunkHolders.get(key);
                        if (current == null) {
                            throw new IllegalStateException("Expected chunk holder to be created");
                        }
                        current.processTicketLevelUpdate(scheduledTasks, changedFullStatus);
                    }
                }
                finally {
                    ChunkHolderManager.CURRENT_TICKET_UPDATE_SCHEDULING.set(prev);
                }
            }
        };
        this.world = world;
        this.taskScheduler = taskScheduler;
        this.ticketLockArea = new ReentrantAreaLock(taskScheduler.getChunkSystemLockShift());
        this.unloadQueue = new ChunkUnloadQueue(world.moonrise$getRegionChunkShift());
    }
    
    public boolean processTicketUpdates(final int chunkX, final int chunkZ) {
        final int ticketShift = 6;
        final int ticketMask = 63;
        final List<ChunkProgressionTask> scheduledTasks = new ArrayList<ChunkProgressionTask>();
        final List<NewChunkHolder> changedFullStatus = new ArrayList<NewChunkHolder>();
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock((chunkX >> 6) - 1 << 6, (chunkZ >> 6) - 1 << 6, (chunkX >> 6) + 1 << 6 | 0x3F, (chunkZ >> 6) + 1 << 6 | 0x3F);
        boolean ret;
        try {
            ret = this.processTicketUpdatesNoLock(chunkX >> 6, chunkZ >> 6, scheduledTasks, changedFullStatus);
        }
        finally {
            this.ticketLockArea.unlock(ticketLock);
        }
        this.addChangedStatuses(changedFullStatus);
        for (int i = 0, len = scheduledTasks.size(); i < len; ++i) {
            scheduledTasks.get(i).schedule();
        }
        return ret;
    }
    
    private boolean processTicketUpdatesNoLock(final int sectionX, final int sectionZ, final List<ChunkProgressionTask> scheduledTasks, final List<NewChunkHolder> changedFullStatus) {
        return this.ticketLevelPropagator.performUpdate(sectionX, sectionZ, this.taskScheduler.schedulingLockArea, scheduledTasks, changedFullStatus);
    }
    
    public List<ChunkHolder> getOldChunkHolders() {
        final List<ChunkHolder> ret = new ArrayList<ChunkHolder>(this.chunkHolders.size() + 1);
        final Iterator<NewChunkHolder> iterator = this.chunkHolders.valueIterator();
        while (iterator.hasNext()) {
            ret.add(iterator.next().vanillaChunkHolder);
        }
        return ret;
    }
    
    public List<NewChunkHolder> getChunkHolders() {
        final List<NewChunkHolder> ret = new ArrayList<NewChunkHolder>(this.chunkHolders.size() + 1);
        final Iterator<NewChunkHolder> iterator = this.chunkHolders.valueIterator();
        while (iterator.hasNext()) {
            ret.add(iterator.next());
        }
        return ret;
    }
    
    public int size() {
        return this.chunkHolders.size();
    }
    
    public Iterable<ChunkHolder> getOldChunkHoldersIterable() {
        return new Iterable<ChunkHolder>() {
            @Override
            public Iterator<ChunkHolder> iterator() {
                final Iterator<NewChunkHolder> iterator = ChunkHolderManager.this.chunkHolders.valueIterator();
                return new Iterator<ChunkHolder>(this) {
                    @Override
                    public boolean hasNext() {
                        return iterator.hasNext();
                    }
                    
                    @Override
                    public ChunkHolder next() {
                        return iterator.next().vanillaChunkHolder;
                    }
                };
            }
        };
    }
    
    public void close(final boolean save, final boolean halt) {
        TickThread.ensureTickThread("Closing world off-main");
        if (halt) {
            ChunkHolderManager.LOGGER.info("Waiting 60s for chunk system to halt for world '" + WorldUtil.getWorldName(this.world));
            if (!this.taskScheduler.halt(true, TimeUnit.SECONDS.toNanos(60L))) {
                ChunkHolderManager.LOGGER.warn("Failed to halt generation/loading tasks for world '" + WorldUtil.getWorldName(this.world));
            }
            else {
                ChunkHolderManager.LOGGER.info("Halted chunk system for world '" + WorldUtil.getWorldName(this.world));
            }
        }
        if (save) {
            this.saveAllChunks(true, true, true, false);
        }
        MoonriseRegionFileIO.flush(this.world);
        if (halt) {
            ChunkHolderManager.LOGGER.info("Waiting 60s for chunk I/O to halt for world '" + WorldUtil.getWorldName(this.world));
            if (!this.taskScheduler.haltIO(true, TimeUnit.SECONDS.toNanos(60L))) {
                ChunkHolderManager.LOGGER.warn("Failed to halt I/O tasks for world '" + WorldUtil.getWorldName(this.world));
            }
            else {
                ChunkHolderManager.LOGGER.info("Halted I/O scheduler for world '" + WorldUtil.getWorldName(this.world));
            }
        }
        final MoonriseRegionFileIO.RegionFileType[] values = MoonriseRegionFileIO.RegionFileType.values();
        for (int length = values.length, i = 0; i < length; ++i) {
            final MoonriseRegionFileIO.RegionFileType type = values[i];
            try {
                MoonriseRegionFileIO.getControllerFor(this.world, type).getCache().close();
            }
            catch (final IOException ex) {
                ChunkHolderManager.LOGGER.error("Failed to close '" + type.name() + "' regionfile cache for world '" + WorldUtil.getWorldName(this.world), (Throwable)ex);
            }
        }
        this.taskScheduler.setShutdown(true);
    }
    
    void ensureInAutosave(final NewChunkHolder holder) {
        if (!this.autoSaveQueue.contains(holder)) {
            holder.lastAutoSave = this.currentTick;
            this.autoSaveQueue.add(holder);
        }
    }
    
    public void autoSave() {
        final List<NewChunkHolder> reschedule = new ArrayList<NewChunkHolder>();
        final long currentTick = this.currentTick;
        final long maxSaveTime = currentTick - Math.max(1L, PlatformHooks.get().configAutoSaveInterval(this.world));
        final int maxToSave = PlatformHooks.get().configMaxAutoSavePerTick(this.world);
        int autoSaved = 0;
        while (autoSaved < maxToSave && !this.autoSaveQueue.isEmpty()) {
            final NewChunkHolder holder = this.autoSaveQueue.first();
            if (holder.lastAutoSave > maxSaveTime) {
                break;
            }
            this.autoSaveQueue.remove(holder);
            holder.lastAutoSave = currentTick;
            if (holder.save(false) != null) {
                ++autoSaved;
            }
            if (!holder.getChunkStatus().isOrAfterFull) {
                continue;
            }
            reschedule.add(holder);
        }
        final Iterator<NewChunkHolder> iterator = reschedule.iterator();
        while (iterator.hasNext()) {
            final NewChunkHolder holder = iterator.next();
            if (holder.getChunkStatus().isOrAfterFull) {
                this.autoSaveQueue.add(holder);
            }
        }
    }
    
    public void saveAllChunks(final boolean flush, final boolean shutdown, final boolean logProgress, final boolean emergency) {
        final List<NewChunkHolder> holders = this.getChunkHolders();
        if (logProgress) {
            if (emergency) {
                ChunkHolderManager.LOGGER.info("Emergency saving all chunkholders for world '" + WorldUtil.getWorldName(this.world));
            }
            else {
                ChunkHolderManager.LOGGER.info("Saving all chunkholders for world '" + WorldUtil.getWorldName(this.world));
            }
        }
        final DecimalFormat format = new DecimalFormat("#0.00");
        int saved = 0;
        long lastLog;
        final long start = lastLog = System.nanoTime();
        final int flushInterval = 200;
        int lastFlush = 0;
        int savedChunk = 0;
        int savedEntity = 0;
        int savedPoi = 0;
        if (shutdown && !emergency) {
            for (int i = 0, len = holders.size(); i < len; ++i) {
                final NewChunkHolder holder = holders.get(i);
                final ChunkAccess currentChunk = holder.getCurrentChunk();
                if (currentChunk instanceof final LevelChunk levelChunk) {
                    PlatformHooks.get().chunkUnloadFromWorld(levelChunk);
                }
            }
        }
        for (int i = 0, len = holders.size(); i < len; ++i) {
            final NewChunkHolder holder = holders.get(i);
            try {
                final NewChunkHolder.SaveStat saveStat = holder.save(shutdown);
                if (saveStat != null) {
                    if (saveStat.savedChunk()) {
                        ++savedChunk;
                        ++saved;
                    }
                    if (saveStat.savedEntityChunk()) {
                        ++savedEntity;
                        ++saved;
                    }
                    if (saveStat.savedPoiChunk()) {
                        ++savedPoi;
                        ++saved;
                    }
                }
            }
            catch (final Throwable thr) {
                ChunkHolderManager.LOGGER.error("Failed to save chunk (" + holder.chunkX + "," + holder.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world), thr);
            }
            if (flush && saved - lastFlush > 100) {
                lastFlush = saved;
                MoonriseRegionFileIO.partialFlush(this.world, 100);
            }
            if (logProgress) {
                final long currTime = System.nanoTime();
                if (currTime - lastLog > TimeUnit.SECONDS.toNanos(10L)) {
                    lastLog = currTime;
                    ChunkHolderManager.LOGGER.info("Saved " + savedChunk + " block chunks, " + savedEntity + " entity chunks, " + savedPoi + " poi chunks in world '" + WorldUtil.getWorldName(this.world) + "', progress: " + format.format((i + 1) / (double)len * 100.0));
                }
            }
        }
        if (flush) {
            MoonriseRegionFileIO.flush(this.world);
            try {
                MoonriseRegionFileIO.flushRegionStorages(this.world);
            }
            catch (final IOException ex) {
                ChunkHolderManager.LOGGER.error("Exception when flushing regions in world '" + WorldUtil.getWorldName(this.world), (Throwable)ex);
            }
        }
        if (logProgress) {
            ChunkHolderManager.LOGGER.info("Saved " + savedChunk + " block chunks, " + savedEntity + " entity chunks, " + savedPoi + " poi chunks in world '" + WorldUtil.getWorldName(this.world) + "' in " + format.format(1.0E-9 * (System.nanoTime() - start)));
        }
    }
    
    public static int convertBetweenTicketLevels(final int level) {
        return ChunkLevel.MAX_LEVEL - level + 1;
    }
    
    public String getTicketDebugString(final long coordinate) {
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(CoordinateUtils.getChunkX(coordinate), CoordinateUtils.getChunkZ(coordinate));
        try {
            final TicketSet tickets = this.tickets.get(coordinate);
            return (tickets != null) ? tickets.first().toString() : "no_ticket";
        }
        finally {
            if (ticketLock != null) {
                this.ticketLockArea.unlock(ticketLock);
            }
        }
    }
    
    public boolean hasTickets() {
        return !this.tickets.isEmpty();
    }
    
    public List<Ticket> getTicketsAt(final int chunkX, final int chunkZ) {
        final long key = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        if (!this.tickets.containsKey(key)) {
            return new ArrayList<Ticket>();
        }
        final ReentrantAreaLock.Node lock = this.ticketLockArea.lock(chunkX, chunkZ);
        try {
            final TicketSet tickets = this.tickets.get(key);
            if (tickets == null) {
                return new ArrayList<Ticket>();
            }
            final List<Ticket> ret = new ArrayList<Ticket>(tickets.size());
            for (final Ticket ticket : tickets) {
                ret.add(ticket);
            }
            return ret;
        }
        finally {
            this.ticketLockArea.unlock(lock);
        }
    }
    
    public Long2ObjectOpenHashMap<Collection<Ticket>> getTicketsCopy() {
        final Long2ObjectOpenHashMap<Collection<Ticket>> ret = new Long2ObjectOpenHashMap<Collection<Ticket>>();
        final Long2ObjectOpenHashMap<LongArrayList> sections = new Long2ObjectOpenHashMap<LongArrayList>();
        final int sectionShift = this.taskScheduler.getChunkSystemLockShift();
        final PrimitiveIterator.OfLong iterator = this.tickets.keyIterator();
        while (iterator.hasNext()) {
            final long coord = iterator.nextLong();
            sections.computeIfAbsent(CoordinateUtils.getChunkKey(CoordinateUtils.getChunkX(coord) >> sectionShift, CoordinateUtils.getChunkZ(coord) >> sectionShift), keyInMap -> new LongArrayList()).add(coord);
        }
        final Iterator<Long2ObjectMap.Entry<LongArrayList>> iterator2 = sections.long2ObjectEntrySet().fastIterator();
        while (iterator2.hasNext()) {
            final Long2ObjectMap.Entry<LongArrayList> entry = iterator2.next();
            final long sectionKey = entry.getLongKey();
            final LongArrayList coordinates = entry.getValue();
            final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(CoordinateUtils.getChunkX(sectionKey) << sectionShift, CoordinateUtils.getChunkZ(sectionKey) << sectionShift);
            try {
                final LongIterator iterator3 = coordinates.iterator();
                while (iterator3.hasNext()) {
                    final long coord2 = iterator3.nextLong();
                    final TicketSet tickets = this.tickets.get(coord2);
                    if (tickets == null) {
                        continue;
                    }
                    ret.put(coord2, tickets.copy());
                }
            }
            finally {
                this.ticketLockArea.unlock(ticketLock);
            }
        }
        return ret;
    }
    
    public Collection<Plugin> getPluginChunkTickets(final int x, final int z) {
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(x, z);
        ImmutableList.Builder<Plugin> ret;
        try {
            final long coordinate = CoordinateUtils.getChunkKey(x, z);
            final TicketSet tickets = this.tickets.get(coordinate);
            if (tickets == null) {
                return (Collection<Plugin>)Collections.emptyList();
            }
            ret = ImmutableList.builder();
            for (final Ticket<?> ticket : tickets) {
                if (ticket.getType() == TicketType.PLUGIN_TICKET) {
                    ret.add((Plugin)ticket.moonrise$getIdentifier());
                }
            }
        }
        finally {
            this.ticketLockArea.unlock(ticketLock);
        }
        return ret.build();
    }
    
    protected final void updateTicketLevel(final long coordinate, final int ticketLevel) {
        if (ticketLevel > ChunkLevel.MAX_LEVEL) {
            this.ticketLevelPropagator.removeSource(CoordinateUtils.getChunkX(coordinate), CoordinateUtils.getChunkZ(coordinate));
        }
        else {
            this.ticketLevelPropagator.setSource(CoordinateUtils.getChunkX(coordinate), CoordinateUtils.getChunkZ(coordinate), convertBetweenTicketLevels(ticketLevel));
        }
    }
    
    private static int getTicketLevelAt(final TicketSet tickets) {
        return tickets.isEmpty() ? (ChunkHolderManager.MAX_TICKET_LEVEL + 1) : tickets.first().getTicketLevel();
    }
    
    public <T> boolean addTicketAtLevel(final TicketType type, final ChunkPos chunkPos, final int level, final T identifier) {
        return this.addTicketAtLevel(type, chunkPos.longKey, level, identifier);
    }
    
    public <T> boolean addTicketAtLevel(final TicketType type, final int chunkX, final int chunkZ, final int level, final T identifier) {
        return this.addTicketAtLevel(type, CoordinateUtils.getChunkKey(chunkX, chunkZ), level, identifier);
    }
    
    private void addExpireCount(final int chunkX, final int chunkZ) {
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        final int sectionShift = this.world.moonrise$getRegionChunkShift();
        final long sectionKey = CoordinateUtils.getChunkKey(chunkX >> sectionShift, chunkZ >> sectionShift);
        this.sectionToChunkToExpireCount.computeIfAbsent(sectionKey, keyInMap -> new Long2IntOpenHashMap()).addTo(chunkKey, 1);
    }
    
    private void removeExpireCount(final int chunkX, final int chunkZ) {
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        final int sectionShift = this.world.moonrise$getRegionChunkShift();
        final long sectionKey = CoordinateUtils.getChunkKey(chunkX >> sectionShift, chunkZ >> sectionShift);
        final Long2IntOpenHashMap removeCounts = this.sectionToChunkToExpireCount.get(sectionKey);
        final int prevCount = removeCounts.addTo(chunkKey, -1);
        if (prevCount == 1) {
            removeCounts.remove(chunkKey);
            if (removeCounts.isEmpty()) {
                this.sectionToChunkToExpireCount.remove(sectionKey);
            }
        }
    }
    
    public <T> boolean addTicketAtLevel(final TicketType type, final long chunk, final int level, final T identifier) {
        return this.addTicketAtLevel(type, chunk, level, identifier, true);
    }
    
     <T> boolean addTicketAtLevel(final TicketType type, final long chunk, final int level, final T identifier, final boolean lock) {
        final long removeDelay = (type.timeout() <= 0L) ? Long.MIN_VALUE : type.timeout();
        if (level > ChunkHolderManager.MAX_TICKET_LEVEL) {
            return false;
        }
        final int chunkX = CoordinateUtils.getChunkX(chunk);
        final int chunkZ = CoordinateUtils.getChunkZ(chunk);
        final Ticket ticket = new Ticket(type, level, removeDelay);
        ticket.moonrise$setIdentifier(identifier);
        final ReentrantAreaLock.Node ticketLock = lock ? this.ticketLockArea.lock(chunkX, chunkZ) : null;
        try {
            final TicketSet ticketsAtChunk = this.tickets.computeIfAbsent(chunk, keyInMap -> new TicketSet(4));
            final int levelBefore = getTicketLevelAt(ticketsAtChunk);
            final Ticket current = ticketsAtChunk.replace(ticket);
            final int levelAfter = getTicketLevelAt(ticketsAtChunk);
            if (current != ticket) {
                final long oldRemoveDelay = current.moonrise$getRemoveDelay();
                if (removeDelay != oldRemoveDelay) {
                    if (oldRemoveDelay != Long.MIN_VALUE && removeDelay == Long.MIN_VALUE) {
                        this.removeExpireCount(chunkX, chunkZ);
                    }
                    else if (oldRemoveDelay == Long.MIN_VALUE) {
                        this.addExpireCount(chunkX, chunkZ);
                    }
                }
            }
            else {
                if (removeDelay != Long.MIN_VALUE) {
                    this.addExpireCount(chunkX, chunkZ);
                }
                this.addTicketCounter(type, chunk);
            }
            if (levelBefore != levelAfter) {
                this.updateTicketLevel(chunk, levelAfter);
            }
            return current == ticket;
        }
        finally {
            if (ticketLock != null) {
                this.ticketLockArea.unlock(ticketLock);
            }
        }
    }
    
    private void addTicketCounter(final TicketType type, final long pos) {
        for (final long counterType : type.moonrise$getCounterTypes()) {
            this.ticketCounters.computeIfAbsent(counterType, counterId -> new ConcurrentLong2LongChainedHashTable()).addTo(pos, 1L, 1L);
        }
    }
    
    private void removeTicketCounter(final TicketType type, final long pos) {
        for (final long counterType : type.moonrise$getCounterTypes()) {
            this.ticketCounters.get(counterType).decFrom(pos, 1L, 0L);
        }
    }
    
    public ConcurrentLong2LongChainedHashTable getTicketCounters(final long counterType) {
        return this.ticketCounters.get(counterType);
    }
    
    public <T> boolean removeTicketAtLevel(final TicketType type, final ChunkPos chunkPos, final int level, final T identifier) {
        return this.removeTicketAtLevel(type, chunkPos.longKey, level, identifier);
    }
    
    public <T> boolean removeTicketAtLevel(final TicketType type, final int chunkX, final int chunkZ, final int level, final T identifier) {
        return this.removeTicketAtLevel(type, CoordinateUtils.getChunkKey(chunkX, chunkZ), level, identifier);
    }
    
    public <T> boolean removeTicketAtLevel(final TicketType type, final long chunk, final int level, final T identifier) {
        return this.removeTicketAtLevel(type, chunk, level, identifier, true);
    }
    
     <T> boolean removeTicketAtLevel(final TicketType type, final long chunk, final int level, final T identifier, final boolean lock) {
        if (level > ChunkHolderManager.MAX_TICKET_LEVEL) {
            return false;
        }
        final int chunkX = CoordinateUtils.getChunkX(chunk);
        final int chunkZ = CoordinateUtils.getChunkZ(chunk);
        final Ticket probe = new Ticket(type, level, 0L);
        probe.moonrise$setIdentifier(identifier);
        final ReentrantAreaLock.Node ticketLock = lock ? this.ticketLockArea.lock(chunkX, chunkZ) : null;
        try {
            final TicketSet ticketsAtChunk = this.tickets.get(chunk);
            if (ticketsAtChunk == null) {
                return false;
            }
            final int oldLevel = getTicketLevelAt(ticketsAtChunk);
            final Ticket ticket = ticketsAtChunk.removeAndGet(probe);
            if (ticket == null) {
                return false;
            }
            final int newLevel = getTicketLevelAt(ticketsAtChunk);
            if (oldLevel != newLevel) {
                final Ticket unknownTicket = new Ticket(TicketType.UNKNOWN, level);
                if (!ticketsAtChunk.add(unknownTicket)) {
                    throw new IllegalStateException("Should have been able to add " + String.valueOf(unknownTicket) + " to " + String.valueOf(ticketsAtChunk));
                }
                this.addExpireCount(chunkX, chunkZ);
                this.addTicketCounter(TicketType.UNKNOWN, chunk);
            }
            final long removeDelay = ticket.moonrise$getRemoveDelay();
            if (removeDelay != Long.MIN_VALUE) {
                this.removeExpireCount(chunkX, chunkZ);
            }
            this.removeTicketCounter(type, chunk);
            return true;
        }
        finally {
            if (ticketLock != null) {
                this.ticketLockArea.unlock(ticketLock);
            }
        }
    }
    
    public <T, V> void addAndRemoveTickets(final long chunk, final TicketType addType, final int addLevel, final T addIdentifier, final TicketType removeType, final int removeLevel, final V removeIdentifier) {
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(CoordinateUtils.getChunkX(chunk), CoordinateUtils.getChunkZ(chunk));
        try {
            this.addTicketAtLevel(addType, chunk, addLevel, addIdentifier, false);
            this.removeTicketAtLevel(removeType, chunk, removeLevel, removeIdentifier, false);
        }
        finally {
            this.ticketLockArea.unlock(ticketLock);
        }
    }
    
    public <T, V> boolean addIfRemovedTicket(final long chunk, final TicketType addType, final int addLevel, final T addIdentifier, final TicketType removeType, final int removeLevel, final V removeIdentifier) {
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(CoordinateUtils.getChunkX(chunk), CoordinateUtils.getChunkZ(chunk));
        try {
            if (this.removeTicketAtLevel(removeType, chunk, removeLevel, removeIdentifier, false)) {
                this.addTicketAtLevel(addType, chunk, addLevel, addIdentifier, false);
                return true;
            }
            return false;
        }
        finally {
            this.ticketLockArea.unlock(ticketLock);
        }
    }
    
    public <T> void removeAllTicketsFor(final TicketType ticketType, final int ticketLevel, final T ticketIdentifier) {
        if (ticketLevel > ChunkHolderManager.MAX_TICKET_LEVEL) {
            return;
        }
        final Long2ObjectOpenHashMap<LongArrayList> sections = new Long2ObjectOpenHashMap<LongArrayList>();
        final int sectionShift = this.taskScheduler.getChunkSystemLockShift();
        final PrimitiveIterator.OfLong iterator = this.tickets.keyIterator();
        while (iterator.hasNext()) {
            final long coord = iterator.nextLong();
            sections.computeIfAbsent(CoordinateUtils.getChunkKey(CoordinateUtils.getChunkX(coord) >> sectionShift, CoordinateUtils.getChunkZ(coord) >> sectionShift), keyInMap -> new LongArrayList()).add(coord);
        }
        final Iterator<Long2ObjectMap.Entry<LongArrayList>> iterator2 = sections.long2ObjectEntrySet().fastIterator();
        while (iterator2.hasNext()) {
            final Long2ObjectMap.Entry<LongArrayList> entry = iterator2.next();
            final long sectionKey = entry.getLongKey();
            final LongArrayList coordinates = entry.getValue();
            final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(CoordinateUtils.getChunkX(sectionKey) << sectionShift, CoordinateUtils.getChunkZ(sectionKey) << sectionShift);
            try {
                final LongIterator iterator3 = coordinates.iterator();
                while (iterator3.hasNext()) {
                    final long coord2 = iterator3.nextLong();
                    this.removeTicketAtLevel(ticketType, coord2, ticketLevel, ticketIdentifier, false);
                }
            }
            finally {
                this.ticketLockArea.unlock(ticketLock);
            }
        }
    }
    
    public static boolean tickTicket(final Ticket ticket) {
        long removeDelay = ticket.moonrise$getRemoveDelay();
        if (removeDelay == Long.MIN_VALUE) {
            return false;
        }
        --removeDelay;
        ticket.moonrise$setRemoveDelay(removeDelay);
        return removeDelay <= 0L;
    }
    
    public void tick() {
        ++this.currentTick;
        final int sectionShift = this.world.moonrise$getRegionChunkShift();
        final List<ChunkProgressionTask> scheduledTasks = new ArrayList<ChunkProgressionTask>();
        final List<NewChunkHolder> changedFullStatus = new ArrayList<NewChunkHolder>();
        Ticket[] removedList = new Ticket[4];
        final PrimitiveIterator.OfLong iterator = this.sectionToChunkToExpireCount.keyIterator();
        while (iterator.hasNext()) {
            final long sectionKey = iterator.nextLong();
            if (!this.sectionToChunkToExpireCount.containsKey(sectionKey)) {
                continue;
            }
            final int lowerChunkX = CoordinateUtils.getChunkX(sectionKey) << sectionShift;
            final int lowerChunkZ = CoordinateUtils.getChunkZ(sectionKey) << sectionShift;
            final int ticketShift = 6;
            final int ticketMask = 63;
            final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock((lowerChunkX >> 6) - 1 << 6, (lowerChunkZ >> 6) - 1 << 6, (lowerChunkX >> 6) + 1 << 6 | 0x3F, (lowerChunkZ >> 6) + 1 << 6 | 0x3F);
            try {
                final Long2IntOpenHashMap chunkToExpireCount = this.sectionToChunkToExpireCount.get(sectionKey);
                if (chunkToExpireCount == null) {
                    continue;
                }
                final Iterator<Long2IntMap.Entry> iterator2 = chunkToExpireCount.long2IntEntrySet().fastIterator();
                while (iterator2.hasNext()) {
                    final Long2IntMap.Entry entry = iterator2.next();
                    final long chunkKey = entry.getLongKey();
                    final int expireCount = entry.getIntValue();
                    final TicketSet tickets = this.tickets.get(chunkKey);
                    final int levelBefore = getTicketLevelAt(tickets);
                    if (tickets.size() > removedList.length) {
                        removedList = new Ticket[tickets.size()];
                    }
                    final int removed = tickets.expireAndRemoveInto(removedList);
                    final int levelAfter = getTicketLevelAt(tickets);
                    if (tickets.isEmpty()) {
                        this.tickets.remove(chunkKey);
                    }
                    if (levelBefore != levelAfter) {
                        this.updateTicketLevel(chunkKey, levelAfter);
                    }
                    final int newExpireCount = expireCount - removed;
                    if (newExpireCount == expireCount) {
                        continue;
                    }
                    if (newExpireCount != 0) {
                        entry.setValue(newExpireCount);
                    }
                    else {
                        iterator2.remove();
                    }
                    for (int i = 0; i < removed; ++i) {
                        this.removeTicketCounter(removedList[i].getType(), chunkKey);
                    }
                }
                if (chunkToExpireCount.isEmpty()) {
                    this.sectionToChunkToExpireCount.remove(sectionKey);
                }
                this.processTicketUpdatesNoLock(lowerChunkX >> 6, lowerChunkZ >> 6, scheduledTasks, changedFullStatus);
            }
            finally {
                this.ticketLockArea.unlock(ticketLock);
            }
            this.addChangedStatuses(changedFullStatus);
            changedFullStatus.clear();
            for (int j = 0, len = scheduledTasks.size(); j < len; ++j) {
                scheduledTasks.get(j).schedule();
            }
            scheduledTasks.clear();
        }
        this.processTicketUpdates();
    }
    
    public NewChunkHolder getChunkHolder(final int chunkX, final int chunkZ) {
        return this.chunkHolders.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    public NewChunkHolder getChunkHolder(final long position) {
        return this.chunkHolders.get(position);
    }
    
    public void raisePriority(final int x, final int z, final Priority priority) {
        final NewChunkHolder chunkHolder = this.getChunkHolder(x, z);
        if (chunkHolder != null) {
            chunkHolder.raisePriority(priority);
        }
    }
    
    public void setPriority(final int x, final int z, final Priority priority) {
        final NewChunkHolder chunkHolder = this.getChunkHolder(x, z);
        if (chunkHolder != null) {
            chunkHolder.setPriority(priority);
        }
    }
    
    public void lowerPriority(final int x, final int z, final Priority priority) {
        final NewChunkHolder chunkHolder = this.getChunkHolder(x, z);
        if (chunkHolder != null) {
            chunkHolder.lowerPriority(priority);
        }
    }
    
    private NewChunkHolder createChunkHolder(final long position) {
        final NewChunkHolder ret = new NewChunkHolder(this.world, CoordinateUtils.getChunkX(position), CoordinateUtils.getChunkZ(position), this.taskScheduler);
        PlatformHooks.get().onChunkHolderCreate(this.world, ret.vanillaChunkHolder);
        return ret;
    }
    
    private NewChunkHolder getOrCreateChunkHolder(final int chunkX, final int chunkZ) {
        return this.getOrCreateChunkHolder(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    private NewChunkHolder getOrCreateChunkHolder(final long position) {
        final int chunkX = CoordinateUtils.getChunkX(position);
        final int chunkZ = CoordinateUtils.getChunkZ(position);
        if (!this.ticketLockArea.isHeldByCurrentThread(chunkX, chunkZ)) {
            throw new IllegalStateException("Must hold ticket level update lock!");
        }
        if (!this.taskScheduler.schedulingLockArea.isHeldByCurrentThread(chunkX, chunkZ)) {
            throw new IllegalStateException("Must hold scheduler lock!!");
        }
        NewChunkHolder current = this.chunkHolders.get(position);
        if (current != null) {
            return current;
        }
        current = this.createChunkHolder(position);
        this.chunkHolders.put(position, current);
        return current;
    }
    
    public ChunkEntitySlices getOrCreateEntityChunk(final int chunkX, final int chunkZ, final boolean transientChunk) {
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Cannot create entity chunk off-main");
        NewChunkHolder current = this.getChunkHolder(chunkX, chunkZ);
        ChunkEntitySlices ret;
        if (current != null && (ret = current.getEntityChunk()) != null && (transientChunk || !ret.isTransient())) {
            return ret;
        }
        final AtomicBoolean isCompleted = new AtomicBoolean();
        final Thread waiter = Thread.currentThread();
        final Long entityLoadId = ChunkTaskScheduler.getNextEntityLoadId();
        NewChunkHolder.GenericDataLoadTaskCallback loadTask = null;
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(chunkX, chunkZ);
        try {
            this.addTicketAtLevel(ChunkTaskScheduler.ENTITY_LOAD, chunkX, chunkZ, ChunkHolderManager.MAX_TICKET_LEVEL, entityLoadId);
            final ReentrantAreaLock.Node schedulingLock = this.taskScheduler.schedulingLockArea.lock(chunkX, chunkZ);
            try {
                current = this.getOrCreateChunkHolder(chunkX, chunkZ);
                if ((ret = current.getEntityChunk()) != null && (transientChunk || !ret.isTransient())) {
                    this.removeTicketAtLevel(ChunkTaskScheduler.ENTITY_LOAD, chunkX, chunkZ, ChunkHolderManager.MAX_TICKET_LEVEL, entityLoadId);
                    return ret;
                }
                if (!transientChunk) {
                    if (current.isEntityChunkNBTLoaded()) {
                        isCompleted.setPlain(true);
                    }
                    else {
                        loadTask = current.getOrLoadEntityData(result -> {
                            isCompleted.set(true);
                            LockSupport.unpark(waiter);
                            return;
                        });
                        final ChunkLoadTask.EntityDataLoadTask entityLoad = current.getEntityDataLoadTask();
                        if (entityLoad != null) {
                            entityLoad.raisePriority(Priority.BLOCKING);
                        }
                    }
                }
            }
            finally {
                this.taskScheduler.schedulingLockArea.unlock(schedulingLock);
            }
        }
        finally {
            this.ticketLockArea.unlock(ticketLock);
        }
        if (loadTask != null) {
            loadTask.schedule();
        }
        if (!transientChunk) {
            boolean interrupted = false;
            while (!isCompleted.get()) {
                interrupted |= Thread.interrupted();
                LockSupport.park();
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
        ret = current.loadInEntityChunk(transientChunk);
        this.removeTicketAtLevel(ChunkTaskScheduler.ENTITY_LOAD, chunkX, chunkZ, ChunkHolderManager.MAX_TICKET_LEVEL, entityLoadId);
        return ret;
    }
    
    public PoiChunk getPoiChunkIfLoaded(final int chunkX, final int chunkZ, final boolean checkLoadInCallback) {
        final NewChunkHolder holder = this.getChunkHolder(chunkX, chunkZ);
        if (holder != null) {
            final PoiChunk ret = holder.getPoiChunk();
            return (ret == null || (checkLoadInCallback && !ret.isLoaded())) ? null : ret;
        }
        return null;
    }
    
    public PoiChunk loadPoiChunk(final int chunkX, final int chunkZ) {
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Cannot create poi chunk off-main");
        NewChunkHolder current = this.getChunkHolder(chunkX, chunkZ);
        PoiChunk ret;
        if (current != null && (ret = current.getPoiChunk()) != null) {
            ret.load();
            return ret;
        }
        final AtomicReference<PoiChunk> completed = new AtomicReference<PoiChunk>();
        final AtomicBoolean isCompleted = new AtomicBoolean();
        final Thread waiter = Thread.currentThread();
        final Long poiLoadId = ChunkTaskScheduler.getNextPoiLoadId();
        NewChunkHolder.GenericDataLoadTaskCallback loadTask = null;
        final ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(chunkX, chunkZ);
        try {
            this.addTicketAtLevel(ChunkTaskScheduler.POI_LOAD, chunkX, chunkZ, ChunkHolderManager.MAX_TICKET_LEVEL, poiLoadId);
            final ReentrantAreaLock.Node schedulingLock = this.taskScheduler.schedulingLockArea.lock(chunkX, chunkZ);
            try {
                current = this.getOrCreateChunkHolder(chunkX, chunkZ);
                if (null == (ret = current.getPoiChunk())) {
                    loadTask = current.getOrLoadPoiData(result -> {
                        completed.setPlain(result.left());
                        isCompleted.set(true);
                        LockSupport.unpark(waiter);
                        return;
                    });
                    final ChunkLoadTask.PoiDataLoadTask poiLoad = current.getPoiDataLoadTask();
                    if (poiLoad != null) {
                        poiLoad.raisePriority(Priority.BLOCKING);
                    }
                }
            }
            finally {
                this.taskScheduler.schedulingLockArea.unlock(schedulingLock);
            }
        }
        finally {
            this.ticketLockArea.unlock(ticketLock);
        }
        if (loadTask != null) {
            loadTask.schedule();
            boolean interrupted = false;
            while (!isCompleted.get()) {
                interrupted |= Thread.interrupted();
                LockSupport.park();
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
            ret = completed.getPlain();
        }
        ret.load();
        this.removeTicketAtLevel(ChunkTaskScheduler.POI_LOAD, chunkX, chunkZ, ChunkHolderManager.MAX_TICKET_LEVEL, poiLoadId);
        return ret;
    }
    
    void addChangedStatuses(final List<NewChunkHolder> changedFullStatus) {
        if (changedFullStatus.isEmpty()) {
            return;
        }
        if (!TickThread.isTickThreadFor(this.world)) {
            this.offThreadPendingFullLoadUpdate.addAll(changedFullStatus);
        }
        else {
            final ArrayDeque<NewChunkHolder> pendingFullLoadUpdate = this.pendingFullLoadUpdate;
            for (int i = 0, len = changedFullStatus.size(); i < len; ++i) {
                pendingFullLoadUpdate.add(changedFullStatus.get(i));
            }
        }
    }
    
    private void removeChunkHolder(final NewChunkHolder holder) {
        holder.onUnload();
        this.autoSaveQueue.remove(holder);
        PlatformHooks.get().onChunkHolderDelete(this.world, holder.vanillaChunkHolder);
        this.chunkHolders.remove(CoordinateUtils.getChunkKey(holder.chunkX, holder.chunkZ));
    }
    
    public void processUnloads() {
        TickThread.ensureTickThread(this.world, "Cannot unload chunks off-main");
        final int sectionShift = this.unloadQueue.coordinateShift;
        final List<ChunkUnloadQueue.SectionToUnload> unloadSectionsForRegion = this.unloadQueue.retrieveForAllRegions();
        int unloadCountTentative = 0;
        for (final ChunkUnloadQueue.SectionToUnload sectionRef : unloadSectionsForRegion) {
            final ChunkUnloadQueue.UnloadSection section = this.unloadQueue.getSectionUnsynchronized(sectionRef.sectionX(), sectionRef.sectionZ());
            if (section == null) {
                continue;
            }
            unloadCountTentative += section.chunks.size();
        }
        if (unloadCountTentative <= 0) {
            return;
        }
        this.processTicketUpdates();
        final int toUnloadCount = Math.max(50, (int)(unloadCountTentative * 0.05));
        int processedCount = 0;
        for (ChunkUnloadQueue.SectionToUnload sectionRef2 : unloadSectionsForRegion) {
            final List<NewChunkHolder> stage1 = new ArrayList<NewChunkHolder>();
            final List<NewChunkHolder.UnloadState> stage2 = new ArrayList<NewChunkHolder.UnloadState>();
            final int sectionLowerX = sectionRef2.sectionX() << sectionShift;
            final int sectionLowerZ = sectionRef2.sectionZ() << sectionShift;
            ReentrantAreaLock.Node ticketLock = this.ticketLockArea.lock(sectionLowerX, sectionLowerZ);
            try {
                final ReentrantAreaLock.Node scheduleLock = this.taskScheduler.schedulingLockArea.lock(sectionLowerX, sectionLowerZ);
                try {
                    final ChunkUnloadQueue.UnloadSection section2 = this.unloadQueue.getSectionUnsynchronized(sectionRef2.sectionX(), sectionRef2.sectionZ());
                    if (section2 == null) {
                        continue;
                    }
                    final int sectionCount = section2.chunks.size();
                    if (sectionCount + processedCount <= toUnloadCount) {
                        final LongIterator iterator = section2.chunks.iterator();
                        while (iterator.hasNext()) {
                            final NewChunkHolder holder = this.chunkHolders.get(iterator.nextLong());
                            if (holder == null) {
                                throw new IllegalStateException();
                            }
                            stage1.add(holder);
                        }
                        this.unloadQueue.removeSection(sectionRef2.sectionX(), sectionRef2.sectionZ());
                    }
                    else {
                        for (int i = 0, len = toUnloadCount - processedCount; i < len; ++i) {
                            final NewChunkHolder holder2 = this.chunkHolders.get(section2.chunks.removeFirstLong());
                            if (holder2 == null) {
                                throw new IllegalStateException();
                            }
                            stage1.add(holder2);
                        }
                    }
                    for (int i = 0, len = stage1.size(); i < len; ++i) {
                        final NewChunkHolder chunkHolder = stage1.get(i);
                        chunkHolder.removeFromUnloadQueue();
                        if (chunkHolder.isSafeToUnload() != null) {
                            ChunkHolderManager.LOGGER.error("Chunkholder " + String.valueOf(chunkHolder) + " is not safe to unload but is inside the unload queue?");
                        }
                        else {
                            final NewChunkHolder.UnloadState state = chunkHolder.unloadStage1();
                            if (state == null) {
                                this.removeChunkHolder(chunkHolder);
                            }
                            else {
                                stage2.add(state);
                            }
                        }
                    }
                }
                finally {
                    this.taskScheduler.schedulingLockArea.unlock(scheduleLock);
                }
            }
            finally {
                this.ticketLockArea.unlock(ticketLock);
            }
            final List<NewChunkHolder> stage3 = new ArrayList<NewChunkHolder>(stage2.size());
            for (int j = 0, len2 = stage2.size(); j < len2; ++j) {
                final NewChunkHolder.UnloadState state2 = stage2.get(j);
                final NewChunkHolder holder = state2.holder();
                holder.unloadStage2(state2);
                stage3.add(holder);
            }
            ticketLock = this.ticketLockArea.lock(sectionLowerX, sectionLowerZ);
            try {
                final ReentrantAreaLock.Node scheduleLock2 = this.taskScheduler.schedulingLockArea.lock(sectionLowerX, sectionLowerZ);
                try {
                    for (int k = 0, len3 = stage3.size(); k < len3; ++k) {
                        final NewChunkHolder holder = stage3.get(k);
                        if (holder.unloadStage3()) {
                            this.removeChunkHolder(holder);
                        }
                        else {
                            this.addTicketAtLevel(ChunkHolderManager.UNLOAD_COOLDOWN, CoordinateUtils.getChunkKey(holder.chunkX, holder.chunkZ), ChunkHolderManager.MAX_TICKET_LEVEL, (Object)null, false);
                        }
                    }
                }
                finally {
                    this.taskScheduler.schedulingLockArea.unlock(scheduleLock2);
                }
            }
            finally {
                this.ticketLockArea.unlock(ticketLock);
            }
            processedCount += stage1.size();
            if (processedCount >= toUnloadCount) {
                break;
            }
        }
    }
    
    private <T, V> boolean processTicketOp(final TicketOperation<T, V> operation) {
        boolean ret = false;
        switch (operation.op.ordinal()) {
            case 0: {
                ret |= this.addTicketAtLevel(operation.ticketType, operation.chunkCoord, operation.ticketLevel, operation.identifier);
                break;
            }
            case 1: {
                ret |= this.removeTicketAtLevel(operation.ticketType, operation.chunkCoord, operation.ticketLevel, operation.identifier);
                break;
            }
            case 2: {
                ret |= this.addIfRemovedTicket(operation.chunkCoord, operation.ticketType, operation.ticketLevel, operation.identifier, operation.ticketType2, operation.ticketLevel2, operation.identifier2);
                break;
            }
            case 3: {
                ret = true;
                this.addAndRemoveTickets(operation.chunkCoord, operation.ticketType, operation.ticketLevel, operation.identifier, operation.ticketType2, operation.ticketLevel2, operation.identifier2);
                break;
            }
        }
        return ret;
    }
    
    public void performTicketUpdates(final Collection<TicketOperation<?, ?>> operations) {
        for (final TicketOperation<?, ?> operation : operations) {
            this.processTicketOp(operation);
        }
    }
    
    public boolean processTicketUpdates() {
        final boolean isTickThread = TickThread.isTickThreadFor(this.world);
        if (!PlatformHooks.get().allowAsyncTicketUpdates() && isTickThread) {
            TickThread.ensureTickThread("Cannot asynchronously process ticket updates");
        }
        boolean ret = false;
        if (this.ticketLevelPropagator.hasPendingUpdates()) {
            final List<ChunkProgressionTask> scheduledTasks = new ArrayList<ChunkProgressionTask>();
            final List<NewChunkHolder> changedFullStatus = new ArrayList<NewChunkHolder>();
            ret |= this.ticketLevelPropagator.performUpdates(this.ticketLockArea, this.taskScheduler.schedulingLockArea, scheduledTasks, changedFullStatus);
            this.addChangedStatuses(changedFullStatus);
            for (int i = 0, len = scheduledTasks.size(); i < len; ++i) {
                scheduledTasks.get(i).schedule();
            }
        }
        if (isTickThread) {
            ret |= this.processPendingFullUpdate();
        }
        return ret;
    }
    
    static List<ChunkProgressionTask> getCurrentTicketUpdateScheduling() {
        return ChunkHolderManager.CURRENT_TICKET_UPDATE_SCHEDULING.get();
    }
    
    private void processOffThreadFullUpdates() {
        final ArrayDeque<NewChunkHolder> pendingFullLoadUpdate = this.pendingFullLoadUpdate;
        final MultiThreadedQueue<NewChunkHolder> offThreadPendingFullLoadUpdate = this.offThreadPendingFullLoadUpdate;
        NewChunkHolder toUpdate;
        while ((toUpdate = offThreadPendingFullLoadUpdate.poll()) != null) {
            pendingFullLoadUpdate.add(toUpdate);
        }
    }
    
    private boolean processPendingFullUpdate() {
        this.processOffThreadFullUpdates();
        final ArrayDeque<NewChunkHolder> pendingFullLoadUpdate = this.pendingFullLoadUpdate;
        boolean ret = false;
        if (pendingFullLoadUpdate.isEmpty()) {
            return ret;
        }
        final List<NewChunkHolder> changedFullStatus = new ArrayList<NewChunkHolder>();
        NewChunkHolder holder;
        while ((holder = pendingFullLoadUpdate.poll()) != null) {
            ret |= holder.handleFullStatusChange(changedFullStatus);
            if (!changedFullStatus.isEmpty()) {
                for (int i = 0, len = changedFullStatus.size(); i < len; ++i) {
                    pendingFullLoadUpdate.add(changedFullStatus.get(i));
                }
                changedFullStatus.clear();
            }
        }
        return ret;
    }
    
    public CompletableFuture<?> addTicketAndLoadWithRadius(final TicketType ticketType, final ChunkPos chunkPos, final int radius, final ChunkStatus status, final Priority priority) {
        final CompletableFuture<?> future = new CompletableFuture<Object>();
        this.world.moonrise$loadChunksAsync(chunkPos.getMiddleBlockPosition(0), radius << 4, status, priority, holders -> future.complete(null));
        return future;
    }
    
    public JsonObject getDebugJson() {
        final JsonObject ret = new JsonObject();
        ret.add("unload_queue", this.unloadQueue.toDebugJson());
        final JsonArray holders = new JsonArray();
        ret.add("chunkholders", holders);
        for (final NewChunkHolder holder : this.getChunkHolders()) {
            holders.add(holder.getDebugJson());
        }
        final JsonArray allTicketsJson = new JsonArray();
        ret.add("tickets", allTicketsJson);
        final Iterator<ConcurrentLong2ReferenceChainedHashTable.TableEntry<TicketSet>> iterator = this.tickets.entryIterator();
        while (iterator.hasNext()) {
            final ConcurrentLong2ReferenceChainedHashTable.TableEntry<TicketSet> coordinateTickets = iterator.next();
            final long coordinate = coordinateTickets.getKey();
            final TicketSet tickets = coordinateTickets.getValue();
            final JsonObject coordinateJson = new JsonObject();
            allTicketsJson.add(coordinateJson);
            coordinateJson.addProperty("chunkX", (long)CoordinateUtils.getChunkX(coordinate));
            coordinateJson.addProperty("chunkZ", (long)CoordinateUtils.getChunkZ(coordinate));
            final JsonArray ticketsSerialized = new JsonArray();
            coordinateJson.add("tickets", ticketsSerialized);
            for (final Ticket ticket : tickets.copyBackingArray()) {
                if (ticket != null) {
                    final JsonObject ticketSerialized = new JsonObject();
                    ticketsSerialized.add(ticketSerialized);
                    ticketSerialized.addProperty("type", ticket.getType().toString());
                    ticketSerialized.addProperty("level", ticket.getTicketLevel());
                    ticketSerialized.addProperty("identifier", Objects.toString(ticket.moonrise$getIdentifier()));
                    ticketSerialized.addProperty("remove_tick", ticket.moonrise$getRemoveDelay());
                }
            }
        }
        return ret;
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        MAX_TICKET_LEVEL = ChunkLevel.MAX_LEVEL;
        UNLOAD_COOLDOWN = ChunkSystemTicketType.create("chunk_system:unload_cooldown", (Comparator<Object>)null, 100L);
        CURRENT_TICKET_UPDATE_SCHEDULING = new ThreadLocal<List<ChunkProgressionTask>>();
    }
    
    public enum TicketOperationType
    {
        ADD, 
        REMOVE, 
        ADD_IF_REMOVED, 
        ADD_AND_REMOVE;
    }
    
    record TicketOperation<T, V>(TicketOperationType op, long chunkCoord, TicketType ticketType, int ticketLevel, T identifier, TicketType ticketType2, int ticketLevel2, V identifier2) {
        private TicketOperation(final TicketOperationType op, final long chunkCoord, final TicketType ticketType, final int ticketLevel, final T identifier) {
            this(op, chunkCoord, ticketType, ticketLevel, identifier, null, 0, null);
        }
        
        public static <T> TicketOperation<T, T> addOp(final ChunkPos chunk, final TicketType type, final int ticketLevel, final T identifier) {
            return addOp(CoordinateUtils.getChunkKey(chunk), type, ticketLevel, identifier);
        }
        
        public static <T> TicketOperation<T, T> addOp(final int chunkX, final int chunkZ, final TicketType type, final int ticketLevel, final T identifier) {
            return addOp(CoordinateUtils.getChunkKey(chunkX, chunkZ), type, ticketLevel, identifier);
        }
        
        public static <T> TicketOperation<T, T> addOp(final long chunk, final TicketType type, final int ticketLevel, final T identifier) {
            return new TicketOperation<T, T>(TicketOperationType.ADD, chunk, type, ticketLevel, identifier);
        }
        
        public static <T> TicketOperation<T, T> removeOp(final ChunkPos chunk, final TicketType type, final int ticketLevel, final T identifier) {
            return removeOp(CoordinateUtils.getChunkKey(chunk), type, ticketLevel, identifier);
        }
        
        public static <T> TicketOperation<T, T> removeOp(final int chunkX, final int chunkZ, final TicketType type, final int ticketLevel, final T identifier) {
            return removeOp(CoordinateUtils.getChunkKey(chunkX, chunkZ), type, ticketLevel, identifier);
        }
        
        public static <T> TicketOperation<T, T> removeOp(final long chunk, final TicketType type, final int ticketLevel, final T identifier) {
            return new TicketOperation<T, T>(TicketOperationType.REMOVE, chunk, type, ticketLevel, identifier);
        }
        
        public static <T, V> TicketOperation<T, V> addIfRemovedOp(final long chunk, final TicketType addType, final int addLevel, final T addIdentifier, final TicketType removeType, final int removeLevel, final V removeIdentifier) {
            return new TicketOperation<T, V>(TicketOperationType.ADD_IF_REMOVED, chunk, addType, addLevel, addIdentifier, removeType, removeLevel, removeIdentifier);
        }
        
        public static <T, V> TicketOperation<T, V> addAndRemove(final long chunk, final TicketType addType, final int addLevel, final T addIdentifier, final TicketType removeType, final int removeLevel, final V removeIdentifier) {
            return new TicketOperation<T, V>(TicketOperationType.ADD_AND_REMOVE, chunk, addType, addLevel, addIdentifier, removeType, removeLevel, removeIdentifier);
        }
    }
}
