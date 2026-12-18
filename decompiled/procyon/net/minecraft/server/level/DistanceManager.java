// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongIterator;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import java.util.Objects;
import net.minecraft.world.level.chunk.LevelChunk;
import it.unimi.dsi.fastutil.longs.LongConsumer;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.util.TriState;
import net.minecraft.util.Mth;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.core.SectionPos;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import net.minecraft.util.thread.TaskScheduler;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.concurrent.Executor;
import ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap;
import net.minecraft.world.level.TicketStorage;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager;

public abstract class DistanceManager implements ChunkSystemDistanceManager, ChunkTickDistanceManager
{
    private static final Logger LOGGER;
    static final int PLAYER_TICKET_LEVEL;
    final Long2ObjectMap<ObjectSet<ServerPlayer>> playersPerChunk;
    public final TicketStorage ticketStorage;
    private final PositionCountingAreaMap<ServerPlayer> spawnChunkTracker;
    
    protected DistanceManager(final TicketStorage ticketStorage, final Executor dispatcher, final Executor mainThreadExecutor) {
        this.playersPerChunk = new Long2ObjectOpenHashMap<ObjectSet<ServerPlayer>>();
        this.spawnChunkTracker = new PositionCountingAreaMap<ServerPlayer>();
        this.ticketStorage = ticketStorage;
        final TaskScheduler<Runnable> taskScheduler = TaskScheduler.wrapExecutor("player ticket throttler", mainThreadExecutor);
        this.ticketStorage.moonrise$setChunkMap(this.moonrise$getChunkMap());
    }
    
    @Override
    public final ChunkHolderManager moonrise$getChunkHolderManager() {
        return this.moonrise$getChunkMap().level.moonrise$getChunkTaskScheduler().chunkHolderManager;
    }
    
    @Override
    public final void moonrise$addPlayer(final ServerPlayer player, final SectionPos pos) {
        this.spawnChunkTracker.add(player, pos.x(), pos.z(), 8);
    }
    
    @Override
    public final void moonrise$removePlayer(final ServerPlayer player, final SectionPos pos) {
        this.spawnChunkTracker.remove(player);
    }
    
    @Override
    public final void moonrise$updatePlayer(final ServerPlayer player, final SectionPos oldPos, final SectionPos newPos, final boolean oldIgnore, final boolean newIgnore) {
        if (newIgnore) {
            this.spawnChunkTracker.remove(player);
        }
        else {
            this.spawnChunkTracker.addOrUpdate(player, newPos.x(), newPos.z(), 8);
        }
    }
    
    @Override
    public final boolean moonrise$hasAnyNearbyNarrow(final int chunkX, final int chunkZ) {
        throw new UnsupportedOperationException();
    }
    
    protected abstract boolean isChunkToRemove(final long p0);
    
    protected abstract ChunkHolder getChunk(final long p0);
    
    protected abstract ChunkHolder updateChunkScheduling(final long p0, final int p1, final ChunkHolder p2, final int p3);
    
    public boolean runAllUpdates(final ChunkMap chunkMap) {
        return this.moonrise$getChunkHolderManager().processTicketUpdates();
    }
    
    public void addPlayer(final SectionPos sectionPos, final ServerPlayer player) {
        final ChunkPos chunkPos = sectionPos.chunk();
        final long packedChunkPos = chunkPos.toLong();
        this.playersPerChunk.computeIfAbsent(packedChunkPos, l -> new ObjectOpenHashSet()).add(player);
    }
    
    public void removePlayer(final SectionPos sectionPos, final ServerPlayer player) {
        final ChunkPos chunkPos = sectionPos.chunk();
        final long packedChunkPos = chunkPos.toLong();
        final ObjectSet<ServerPlayer> set = this.playersPerChunk.get(packedChunkPos);
        if (set != null) {
            set.remove(player);
        }
        if (set == null || set.isEmpty()) {
            this.playersPerChunk.remove(packedChunkPos);
        }
    }
    
    private int getPlayerTicketLevel() {
        throw new UnsupportedOperationException();
    }
    
    public boolean inEntityTickingRange(final long chunkPos) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(chunkPos);
        return chunkHolder != null && chunkHolder.isEntityTickingReady();
    }
    
    public boolean inBlockTickingRange(final long chunkPos) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(chunkPos);
        return chunkHolder != null && chunkHolder.isTickingReady();
    }
    
    public int getChunkLevel(final long chunkPos, final boolean simulate) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(chunkPos);
        return (chunkHolder == null) ? (ChunkHolderManager.MAX_TICKET_LEVEL + 1) : chunkHolder.getTicketLevel();
    }
    
    protected void updatePlayerTickets(final int viewDistance) {
        this.moonrise$getChunkMap().setServerViewDistance(viewDistance);
    }
    
    public void updateSimulationDistance(final int simulationDistance) {
        final int clamped = Mth.clamp(simulationDistance, 0, MoonriseConstants.MAX_VIEW_DISTANCE);
        this.moonrise$getChunkMap().level.moonrise$getPlayerChunkLoader().setTickDistance(clamped);
    }
    
    public int getNaturalSpawnChunkCount() {
        return this.spawnChunkTracker.getTotalPositions();
    }
    
    public TriState hasPlayersNearby(final long chunkPos) {
        return this.spawnChunkTracker.hasObjectsNear(CoordinateUtils.getChunkX(chunkPos), CoordinateUtils.getChunkZ(chunkPos)) ? TriState.DEFAULT : TriState.FALSE;
    }
    
    public void forEachEntityTickingChunk(final LongConsumer action) {
        final ReferenceList<LevelChunk> chunks = this.moonrise$getChunkMap().level.moonrise$getEntityTickingChunks();
        final LevelChunk[] raw = chunks.getRawDataUnchecked();
        final int size = chunks.size();
        Objects.checkFromToIndex(0, size, raw.length);
        for (final LevelChunk chunk : raw) {
            action.accept(CoordinateUtils.getChunkKey(chunk.getPos()));
        }
    }
    
    public LongIterator getSpawnCandidateChunks() {
        return this.spawnChunkTracker.getPositions().iterator();
    }
    
    public String getDebugStatus() {
        return "N/A";
    }
    
    public boolean hasTickets() {
        return this.ticketStorage.hasTickets();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        PLAYER_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
    }
    
    class FixedPlayerDistanceChunkTracker extends ChunkTracker
    {
        protected final Long2ByteMap chunks;
        protected final int maxDistance;
        
        protected FixedPlayerDistanceChunkTracker(final int maxDistance) {
            super(maxDistance + 2, 16, 256);
            this.chunks = new Long2ByteOpenHashMap();
            this.maxDistance = maxDistance;
            this.chunks.defaultReturnValue((byte)(maxDistance + 2));
        }
        
        @Override
        protected int getLevel(final long sectionPos) {
            return this.chunks.get(sectionPos);
        }
        
        @Override
        protected void setLevel(final long sectionPos, final int level) {
            byte b;
            if (level > this.maxDistance) {
                b = this.chunks.remove(sectionPos);
            }
            else {
                b = this.chunks.put(sectionPos, (byte)level);
            }
            this.onLevelChange(sectionPos, b, level);
        }
        
        protected void onLevelChange(final long chunkPos, final int oldLevel, final int newLevel) {
        }
        
        @Override
        protected int getLevelFromSource(final long pos) {
            return this.havePlayer(pos) ? 0 : Integer.MAX_VALUE;
        }
        
        private boolean havePlayer(final long chunkPos) {
            final ObjectSet<ServerPlayer> set = DistanceManager.this.playersPerChunk.get(chunkPos);
            return set != null && !set.isEmpty();
        }
        
        public void runAllUpdates() {
            this.runUpdates(Integer.MAX_VALUE);
        }
    }
}
