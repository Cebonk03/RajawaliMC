// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.server.MinecraftServer;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionStage;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import com.universeprojects.util.secureseed.Globals;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.entity.Player;
import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.entity.Entity;
import java.util.Iterator;
import com.universeprojects.util.thread.Threads;
import net.minecraft.util.profiling.ProfilerFiller;
import java.util.function.BooleanSupplier;
import net.minecraft.world.level.chunk.LightChunk;
import java.util.Arrays;
import net.minecraft.world.level.ChunkPos;
import java.nio.file.Path;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.core.HolderLookup;
import java.io.IOException;
import net.minecraft.util.FileUtil;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.function.Supplier;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.chunk.ChunkGenerator;
import java.util.concurrent.Executor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.storage.LevelStorageSource;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.gamerules.GameRules;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import java.util.function.Consumer;
import java.util.Objects;
import ca.spottedleaf.concurrentutil.util.Priority;
import java.util.concurrent.CompletableFuture;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import java.util.concurrent.atomic.AtomicBoolean;
import ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.NaturalSpawner;
import java.util.Set;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.List;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemServerChunkCache;
import net.minecraft.world.level.chunk.ChunkSource;

public class ServerChunkCache extends ChunkSource implements ChunkSystemServerChunkCache
{
    private static final Logger LOGGER;
    private final DistanceManager distanceManager;
    private final ServerLevel level;
    public final Thread mainThread;
    final ThreadedLevelLightEngine lightEngine;
    public final MainThreadExecutor mainThreadProcessor;
    public final ChunkMap chunkMap;
    private final DimensionDataStorage dataStorage;
    private final TicketStorage ticketStorage;
    private long lastInhabitedUpdate;
    public boolean spawnEnemies;
    public boolean spawnFriendlies;
    private static final int CACHE_SIZE = 4;
    private final long[] lastChunkPos;
    private final ChunkStatus[] lastChunkStatus;
    private final ChunkAccess[] lastChunk;
    private final List<LevelChunk> spawningChunks;
    private final Set<ChunkHolder> chunkHoldersToBroadcast;
    @VisibleForDebug
    private volatile NaturalSpawner.SpawnState lastSpawnState;
    public final ConcurrentLong2ReferenceChainedHashTable<LevelChunk> fullChunks;
    long chunkFutureAwaitCounter;
    private final SimpleThreadUnsafeRandom shuffleRandom;
    public boolean firstRunSpawnCounts;
    public final AtomicBoolean spawnCountsReady;
    
    public int getFullChunksCount() {
        return this.fullChunks.size();
    }
    
    @Override
    public final void moonrise$setFullChunk(final int chunkX, final int chunkZ, final LevelChunk chunk) {
        final long key = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        if (chunk == null) {
            this.fullChunks.remove(key);
        }
        else {
            this.fullChunks.put(key, chunk);
        }
    }
    
    @Override
    public final LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
        return this.fullChunks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    private ChunkAccess syncLoad(final int chunkX, final int chunkZ, final ChunkStatus toStatus) {
        final ChunkTaskScheduler chunkTaskScheduler = this.level.moonrise$getChunkTaskScheduler();
        final CompletableFuture<ChunkAccess> completable = new CompletableFuture<ChunkAccess>();
        final ChunkTaskScheduler chunkTaskScheduler2 = chunkTaskScheduler;
        final boolean addTicket = true;
        final Priority blocking = Priority.BLOCKING;
        final CompletableFuture<ChunkAccess> obj = completable;
        Objects.requireNonNull(obj);
        chunkTaskScheduler2.scheduleChunkLoad(chunkX, chunkZ, toStatus, addTicket, blocking, (Consumer<ChunkAccess>)obj::complete);
        if (!completable.isDone() && chunkTaskScheduler.hasShutdown()) {
            throw new IllegalStateException("Chunk system has shut down, cannot process chunk requests in world '" + WorldUtil.getWorldName(this.level) + "' at (" + chunkX + "," + chunkZ + ") status: " + String.valueOf(toStatus));
        }
        if (TickThread.isTickThreadFor(this.level, chunkX, chunkZ)) {
            ChunkTaskScheduler.pushChunkWait(this.level, chunkX, chunkZ);
            final MainThreadExecutor mainThreadProcessor = this.mainThreadProcessor;
            final CompletableFuture<ChunkAccess> obj2 = completable;
            Objects.requireNonNull(obj2);
            mainThreadProcessor.managedBlock(obj2::isDone);
            ChunkTaskScheduler.popChunkWait();
        }
        final ChunkAccess ret = completable.join();
        if (ret == null) {
            throw new IllegalStateException("Chunk not loaded when requested");
        }
        return ret;
    }
    
    private ChunkAccess getChunkFallback(final int chunkX, final int chunkZ, final ChunkStatus toStatus, final boolean load) {
        final ChunkTaskScheduler chunkTaskScheduler = this.level.moonrise$getChunkTaskScheduler();
        final ChunkHolderManager chunkHolderManager = chunkTaskScheduler.chunkHolderManager;
        final NewChunkHolder currentChunk = chunkHolderManager.getChunkHolder(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        final ChunkAccess ifPresent = (currentChunk == null) ? null : currentChunk.getChunkIfPresent(toStatus);
        if (ifPresent != null && (toStatus != ChunkStatus.FULL || currentChunk.isFullChunkReady())) {
            return ifPresent;
        }
        final PlatformHooks platformHooks = PlatformHooks.get();
        if (platformHooks.hasCurrentlyLoadingChunk() && currentChunk != null) {
            final ChunkAccess loading = platformHooks.getCurrentlyLoadingChunk(currentChunk.vanillaChunkHolder);
            if (loading != null && TickThread.isTickThread()) {
                return loading;
            }
        }
        return load ? this.syncLoad(chunkX, chunkZ, toStatus) : null;
    }
    
    private void iterateTickingChunksFaster() {
        final ServerLevel world = this.level;
        final int randomTickSpeed = world.getGameRules().get(GameRules.RANDOM_TICK_SPEED);
        if (randomTickSpeed <= 0) {
            return;
        }
        final ReferenceList<LevelChunk> entityTickingChunks = world.moonrise$getEntityTickingChunks();
        final LevelChunk[] raw = entityTickingChunks.getRawDataUnchecked();
        for (int size = entityTickingChunks.size(), i = 0; i < size; ++i) {
            final LevelChunk levelChunk = raw[i];
            if (levelChunk != null) {
                world.tickChunk(levelChunk, randomTickSpeed);
            }
            if (!UniverseConfig.enableParallelWorldTicking && (i & 0x7) == 0x0) {
                this.level.getServer().moonrise$executeMidTickTasks();
            }
        }
    }
    
    public ServerChunkCache(final ServerLevel level, final LevelStorageSource.LevelStorageAccess levelStorageAccess, final DataFixer fixerUpper, final StructureTemplateManager structureManager, final Executor dispatcher, final ChunkGenerator generator, final int viewDistance, final int simulationDistance, final boolean sync, final ChunkStatusUpdateListener chunkStatusListener, final Supplier<DimensionDataStorage> overworldDataStorage) {
        this.spawnEnemies = true;
        this.spawnFriendlies = true;
        this.lastChunkPos = new long[4];
        this.lastChunkStatus = new ChunkStatus[4];
        this.lastChunk = new ChunkAccess[4];
        this.spawningChunks = ReferenceArrayList.wrap(new LevelChunk[0]);
        this.chunkHoldersToBroadcast = new ReferenceOpenHashSet<ChunkHolder>();
        this.fullChunks = new ConcurrentLong2ReferenceChainedHashTable<LevelChunk>();
        this.shuffleRandom = new SimpleThreadUnsafeRandom(0L);
        this.firstRunSpawnCounts = true;
        this.spawnCountsReady = new AtomicBoolean(false);
        this.level = level;
        this.mainThreadProcessor = new MainThreadExecutor(level);
        this.mainThread = Thread.currentThread();
        final Path path = levelStorageAccess.getDimensionPath(level.dimension()).resolve("data");
        try {
            FileUtil.createDirectoriesSafe(path);
        }
        catch (final IOException var14) {
            ServerChunkCache.LOGGER.error("Failed to create dimension data storage directory", var14);
        }
        this.dataStorage = new DimensionDataStorage(path, fixerUpper, level.registryAccess());
        this.ticketStorage = this.dataStorage.computeIfAbsent(TicketStorage.TYPE);
        this.chunkMap = new ChunkMap(level, levelStorageAccess, fixerUpper, structureManager, dispatcher, this.mainThreadProcessor, this, generator, chunkStatusListener, overworldDataStorage, this.ticketStorage, viewDistance, sync);
        this.lightEngine = this.chunkMap.getLightEngine();
        (this.distanceManager = this.chunkMap.getDistanceManager()).updateSimulationDistance(simulationDistance);
        this.clearCache();
    }
    
    public boolean isChunkLoaded(final int chunkX, final int chunkZ) {
        final ChunkHolder chunk = this.chunkMap.getUpdatingChunkIfPresent(ChunkPos.asLong(chunkX, chunkZ));
        return chunk != null && chunk.getFullChunkNow() != null;
    }
    
    public ChunkAccess getChunkAtImmediately(final int x, final int z) {
        final ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
        if (holder == null) {
            return null;
        }
        return holder.getLatestChunk();
    }
    
    public void addTicketAtLevel(final TicketType ticketType, final ChunkPos chunkPos, final int ticketLevel) {
        this.ticketStorage.addTicket(new Ticket(ticketType, ticketLevel), chunkPos);
    }
    
    public void removeTicketAtLevel(final TicketType ticketType, final ChunkPos chunkPos, final int ticketLevel) {
        this.ticketStorage.removeTicket(new Ticket(ticketType, ticketLevel), chunkPos);
    }
    
    public LevelChunk getChunkAtIfCachedImmediately(final int x, final int z) {
        final long k = ChunkPos.asLong(x, z);
        final ChunkHolder playerChunk = this.getVisibleChunkIfPresent(k);
        if (playerChunk == null) {
            return null;
        }
        return playerChunk.getFullChunkNowUnchecked();
    }
    
    public LevelChunk getChunkAtIfLoadedImmediately(final int x, final int z) {
        return this.fullChunks.get(ChunkPos.asLong(x, z));
    }
    
    @Override
    public ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }
    
    private ChunkHolder getVisibleChunkIfPresent(final long chunkPos) {
        return this.chunkMap.getVisibleChunkIfPresent(chunkPos);
    }
    
    private void storeInCache(final long chunkPos, final ChunkAccess chunk, final ChunkStatus chunkStatus) {
        for (int i = 3; i > 0; --i) {
            this.lastChunkPos[i] = this.lastChunkPos[i - 1];
            this.lastChunkStatus[i] = this.lastChunkStatus[i - 1];
            this.lastChunk[i] = this.lastChunk[i - 1];
        }
        this.lastChunkPos[0] = chunkPos;
        this.lastChunkStatus[0] = chunkStatus;
        this.lastChunk[0] = chunk;
    }
    
    @Override
    public ChunkAccess getChunk(final int x, final int z, final ChunkStatus chunkStatus, final boolean requireChunk) {
        if (chunkStatus != ChunkStatus.FULL) {
            return this.getChunkFallback(x, z, chunkStatus, requireChunk);
        }
        final LevelChunk ret = this.fullChunks.get(CoordinateUtils.getChunkKey(x, z));
        if (ret != null) {
            return ret;
        }
        return requireChunk ? this.getChunkFallback(x, z, chunkStatus, requireChunk) : null;
    }
    
    @Override
    public LevelChunk getChunkNow(final int chunkX, final int chunkZ) {
        final LevelChunk ret = this.fullChunks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        if (!PlatformHooks.get().hasCurrentlyLoadingChunk()) {
            return ret;
        }
        if (ret != null || !TickThread.isTickThread()) {
            return ret;
        }
        final NewChunkHolder holder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        if (holder == null) {
            return ret;
        }
        return PlatformHooks.get().getCurrentlyLoadingChunk(holder.vanillaChunkHolder);
    }
    
    private void clearCache() {
        Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
        Arrays.fill(this.lastChunkStatus, null);
        Arrays.fill(this.lastChunk, null);
    }
    
    public CompletableFuture<ChunkResult<ChunkAccess>> getChunkFuture(final int x, final int z, final ChunkStatus chunkStatus, final boolean requireChunk) {
        final boolean flag = Thread.currentThread() == this.mainThread;
        CompletableFuture<ChunkResult<ChunkAccess>> chunkFutureMainThread;
        if (flag) {
            chunkFutureMainThread = this.getChunkFutureMainThread(x, z, chunkStatus, requireChunk);
            final MainThreadExecutor mainThreadProcessor = this.mainThreadProcessor;
            final CompletableFuture<ChunkResult<ChunkAccess>> obj = chunkFutureMainThread;
            Objects.requireNonNull(obj);
            mainThreadProcessor.managedBlock(obj::isDone);
        }
        else {
            chunkFutureMainThread = CompletableFuture.supplyAsync(() -> this.getChunkFutureMainThread(x, z, chunkStatus, requireChunk), this.mainThreadProcessor).thenCompose(future -> future);
        }
        return chunkFutureMainThread;
    }
    
    private CompletableFuture<ChunkResult<ChunkAccess>> getChunkFutureMainThread(final int x, final int z, final ChunkStatus chunkStatus, final boolean requireChunk) {
        TickThread.ensureTickThread(this.level, x, z, "Scheduling chunk load off-main");
        final int minLevel = ChunkLevel.byStatus(chunkStatus);
        final NewChunkHolder chunkHolder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(x, z);
        final boolean needsFullScheduling = chunkStatus == ChunkStatus.FULL && (chunkHolder == null || !chunkHolder.getChunkStatus().isOrAfterFull);
        if ((chunkHolder == null || chunkHolder.getTicketLevel() > minLevel || needsFullScheduling) && !requireChunk) {
            return GenerationChunkHolder.UNLOADED_CHUNK_FUTURE;
        }
        final ChunkAccess ifPresent = (chunkHolder == null) ? null : chunkHolder.getChunkIfPresent(chunkStatus);
        if (needsFullScheduling || ifPresent == null) {
            final CompletableFuture<ChunkResult<ChunkAccess>> ret = new CompletableFuture<ChunkResult<ChunkAccess>>();
            final Consumer<ChunkAccess> complete = chunk -> {
                if (chunk == null) {
                    ret.complete(GenerationChunkHolder.UNLOADED_CHUNK);
                }
                else {
                    ret.complete(ChunkResult.of(chunk));
                }
                return;
            };
            this.level.moonrise$getChunkTaskScheduler().scheduleChunkLoad(x, z, chunkStatus, true, Priority.HIGHER, complete);
            return ret;
        }
        return CompletableFuture.completedFuture(ChunkResult.of(ifPresent));
    }
    
    @Override
    public boolean hasChunk(final int x, final int z) {
        return this.getChunkNow(x, z) != null;
    }
    
    @Override
    public LightChunk getChunkForLighting(final int chunkX, final int chunkZ) {
        final NewChunkHolder newChunkHolder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        if (newChunkHolder == null) {
            return null;
        }
        return newChunkHolder.getChunkIfPresentUnchecked(ChunkStatus.INITIALIZE_LIGHT.getParent());
    }
    
    @Override
    public Level getLevel() {
        return this.level;
    }
    
    public boolean pollTask() {
        return this.mainThreadProcessor.pollTask();
    }
    
    public boolean runDistanceManagerUpdates() {
        return this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates();
    }
    
    public boolean isPositionTicking(final long chunkPos) {
        final NewChunkHolder newChunkHolder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
        return newChunkHolder != null && newChunkHolder.isTickingReady();
    }
    
    public void save(final boolean flush) {
        this.chunkMap.saveAllChunks(flush);
    }
    
    @Override
    public void close() throws IOException {
        this.close(true);
    }
    
    public void close(final boolean save) throws IOException {
        this.dataStorage.close();
        this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.close(save, true);
    }
    
    public void purgeUnload() {
    }
    
    @Override
    public void tick(final BooleanSupplier hasTimeLeft, final boolean tickChunks) {
        if (this.level.tickRateManager().runsNormally() || !tickChunks || this.level.spigotConfig.unloadFrozenChunks) {
            this.ticketStorage.purgeStaleTickets(this.chunkMap);
        }
        this.runDistanceManagerUpdates();
        if (tickChunks) {
            this.level.moonrise$getPlayerChunkLoader().tick();
            this.tickChunks();
            this.chunkMap.tick();
        }
        this.chunkMap.tick(hasTimeLeft);
        this.clearCache();
    }
    
    private void tickChunks() {
        if (!UniverseConfig.disableSpawnerChunkTickIteration && UniverseConfig.enableAsynchronousMobSpawning && this.level.tickRateManager().runsNormally()) {
            for (final ServerPlayer player : this.level.players) {
                for (int ii = 0; ii < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ++ii) {
                    player.mobCounts[ii] = 0;
                    int newBackoff = player.mobBackoffCounts[ii] - 1;
                    if (newBackoff < 0) {
                        newBackoff = 0;
                    }
                    player.mobBackoffCounts[ii] = newBackoff;
                }
            }
        }
        final long gameTime = this.level.getGameTime();
        final long l = gameTime - this.lastInhabitedUpdate;
        this.lastInhabitedUpdate = gameTime;
        if (!this.level.isDebug()) {
            if (this.level.tickRateManager().runsNormally()) {
                this.level.resetIceAndSnowTick();
                this.tickChunks(null, l);
            }
            this.broadcastChangedChunks(null);
        }
        if (!UniverseConfig.disableSpawnerChunkTickIteration && UniverseConfig.enableAsynchronousMobSpawning) {
            if (this.firstRunSpawnCounts) {
                this.firstRunSpawnCounts = false;
                this.spawnCountsReady.set(true);
            }
            if (this.spawnCountsReady.getAndSet(false)) {
                final int mapped = this.distanceManager.getNaturalSpawnChunkCount();
                final Entity[] entities = this.level.moonrise$getEntityLookup().all();
                Threads.MOB_SPAWN_EXECUTOR.submit(() -> {
                    this.lastSpawnState = NaturalSpawner.createState(mapped, entities, this.level);
                    this.spawnCountsReady.set(true);
                });
            }
        }
    }
    
    private void broadcastChangedChunks(final ProfilerFiller profiler) {
        for (final ChunkHolder chunkHolder : this.chunkHoldersToBroadcast) {
            final LevelChunk tickingChunk = chunkHolder.getChunkToSend();
            if (tickingChunk != null) {
                chunkHolder.broadcastChanges(tickingChunk);
            }
        }
        this.chunkHoldersToBroadcast.clear();
    }
    
    private void tickChunks(final ProfilerFiller profiler, final long timeInhabited) {
        final boolean flag = this.level.getGameRules().get(GameRules.SPAWN_MOBS) && !this.level.players().isEmpty();
        if (!UniverseConfig.disableSpawnerChunkTickIteration) {
            final int naturalSpawnChunkCount = this.distanceManager.getNaturalSpawnChunkCount();
            if ((this.spawnFriendlies || this.spawnEnemies) && this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                if (!UniverseConfig.enableAsynchronousMobSpawning) {
                    for (final ServerPlayer player : this.level.players) {
                        for (int ii = 0; ii < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ++ii) {
                            player.mobCounts[ii] = 0;
                            int newBackoff = player.mobBackoffCounts[ii] - 1;
                            if (newBackoff < 0) {
                                newBackoff = 0;
                            }
                            player.mobBackoffCounts[ii] = newBackoff;
                        }
                    }
                    this.lastSpawnState = NaturalSpawner.createState(naturalSpawnChunkCount, this.level.moonrise$getEntityLookup().all(), this::getFullChunk, null, true);
                }
            }
            else {
                this.lastSpawnState = NaturalSpawner.createState(naturalSpawnChunkCount, this.level.moonrise$getEntityLookup().all(), this::getFullChunk, this.level.paperConfig().entities.spawning.perPlayerMobSpawns ? null : new LocalMobCapCalculator(this.chunkMap), false);
                this.spawnCountsReady.set(true);
            }
            List<MobCategory> filteredSpawningCategories;
            if (flag && (this.spawnEnemies || this.spawnFriendlies)) {
                for (final ServerPlayer entityPlayer : this.level.players()) {
                    int chunkRange = Math.min(this.level.spigotConfig.mobSpawnRange, entityPlayer.getBukkitEntity().getViewDistance());
                    chunkRange = Math.min(chunkRange, 8);
                    (entityPlayer.playerNaturallySpawnedEvent = new PlayerNaturallySpawnCreaturesEvent(entityPlayer.getBukkitEntity(), (byte)chunkRange)).callEvent();
                    this.level.natureSpawnChunkMap.addPlayer(entityPlayer);
                }
                final boolean flag2 = this.level.ticksPerSpawnCategory[SpawnCategory.ANIMAL.ordinal()] != 0L && this.level.getGameTime() % this.level.ticksPerSpawnCategory[SpawnCategory.ANIMAL.ordinal()] == 0L;
                filteredSpawningCategories = NaturalSpawner.getFilteredSpawningCategories(this.lastSpawnState, this.spawnFriendlies, this.spawnEnemies, flag2, this.level);
            }
            else {
                filteredSpawningCategories = List.of();
            }
            final ReferenceArrayList<LevelChunk> list = (ReferenceArrayList)this.spawningChunks;
            try {
                if (!UniverseConfig.enableAsynchronousMobSpawning || this.spawnCountsReady.get()) {
                    final NaturalSpawner.SpawnState currentState = this.lastSpawnState;
                    if (currentState != null) {
                        currentState.applyPerPlayerMobCount(this.level);
                        this.level.natureSpawnChunkMap.build();
                        final ReferenceList<LevelChunk> chunks = this.level.moonrise$getEntityTickingChunks();
                        if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                            final LevelChunk[] raw = chunks.getRawDataUnchecked();
                            for (int itr = 0, length = chunks.size(); itr < length; ++itr) {
                                final LevelChunk chunk = raw[itr];
                                if (chunk != null && this.level.natureSpawnChunkMap.contains(chunk.locX, chunk.locZ)) {
                                    list.add(chunk);
                                }
                            }
                            this.shuffleRandom.setSeed(this.level.random.nextLong());
                            Util.shuffle(list, this.shuffleRandom);
                            final LevelChunk[] spawningChunks = list.elements();
                            for (int itr2 = 0, len = list.size(); itr2 < len; ++itr2) {
                                this.tickSpawningChunk(spawningChunks[itr2], timeInhabited, filteredSpawningCategories, currentState);
                            }
                        }
                        else {
                            final LevelChunk[] spawningChunks2 = chunks.getRawDataUnchecked();
                            for (int itr = 0, len2 = chunks.size(); itr < len2; ++itr) {
                                final LevelChunk spawningChunk = spawningChunks2[itr];
                                if (spawningChunk != null && this.level.natureSpawnChunkMap.contains(spawningChunk.locX, spawningChunk.locZ)) {
                                    this.tickSpawningChunk(spawningChunks2[itr], timeInhabited, filteredSpawningCategories, currentState);
                                }
                            }
                        }
                    }
                }
            }
            finally {
                this.level.natureSpawnChunkMap.clear();
                list.clear();
            }
        }
        else if (!this.spawningChunks.isEmpty()) {
            this.spawningChunks.clear();
        }
        if (!UniverseConfig.disableChunkTicking) {
            this.iterateTickingChunksFaster();
        }
        if (flag) {
            this.level.tickCustomSpawners(this.spawnEnemies);
        }
    }
    
    private void tickSpawningChunk(final LevelChunk chunk, final long timeInhabited, final List<MobCategory> spawnCategories, final NaturalSpawner.SpawnState spawnState) {
        chunk.incrementInhabitedTime(timeInhabited);
        this.level.tickThunder(chunk);
        if (!spawnCategories.isEmpty() && this.level.getWorldBorder().isWithinBounds(chunk)) {
            NaturalSpawner.spawnForChunk(this.level, chunk, spawnState, spawnCategories);
        }
    }
    
    private void getFullChunk(final long chunkPos, final Consumer<LevelChunk> fullChunkGetter) {
        final LevelChunk fullChunk = this.fullChunks.get(chunkPos);
        if (fullChunk != null) {
            fullChunkGetter.accept(fullChunk);
        }
    }
    
    @Override
    public String gatherStats() {
        return Integer.toString(this.getLoadedChunksCount());
    }
    
    @VisibleForTesting
    public int getPendingTasksCount() {
        return this.mainThreadProcessor.getPendingTasksCount();
    }
    
    public ChunkGenerator getGenerator() {
        Globals.init(this.level);
        return this.chunkMap.generator();
    }
    
    public ChunkGeneratorStructureState getGeneratorState() {
        return this.chunkMap.generatorState();
    }
    
    public RandomState randomState() {
        return this.chunkMap.randomState();
    }
    
    @Override
    public int getLoadedChunksCount() {
        return this.chunkMap.size();
    }
    
    public void blockChanged(final BlockPos pos) {
        final int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
        final int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
        final ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(ChunkPos.asLong(sectionPosX, sectionPosZ));
        if (visibleChunkIfPresent != null && visibleChunkIfPresent.blockChanged(pos)) {
            this.chunkHoldersToBroadcast.add(visibleChunkIfPresent);
        }
    }
    
    @Override
    public void onLightUpdate(final LightLayer lightLayer, final SectionPos pos) {
        this.mainThreadProcessor.execute(() -> {
            final ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(pos.chunk().toLong());
            if (visibleChunkIfPresent != null && visibleChunkIfPresent.sectionLightChanged(lightLayer, pos.y())) {
                this.chunkHoldersToBroadcast.add(visibleChunkIfPresent);
            }
        });
    }
    
    public boolean hasActiveTickets() {
        return this.ticketStorage.shouldKeepDimensionActive();
    }
    
    public void addTicket(final Ticket ticket, final ChunkPos chunkPos) {
        this.ticketStorage.addTicket(ticket, chunkPos);
    }
    
    public CompletableFuture<?> addTicketAndLoadWithRadius(final TicketType ticketType, final ChunkPos chunkPos, final int radius) {
        return this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAndLoadWithRadius(ticketType, chunkPos, radius, ChunkStatus.FULL, Priority.NORMAL);
    }
    
    public void addTicketWithRadius(final TicketType ticketType, final ChunkPos chunkPos, final int radius) {
        this.ticketStorage.addTicketWithRadius(ticketType, chunkPos, radius);
    }
    
    public void removeTicketWithRadius(final TicketType ticketType, final ChunkPos chunkPos, final int radius) {
        this.ticketStorage.removeTicketWithRadius(ticketType, chunkPos, radius);
    }
    
    @Override
    public boolean updateChunkForced(final ChunkPos chunkPos, final boolean add) {
        return this.ticketStorage.updateChunkForced(chunkPos, add);
    }
    
    @Override
    public LongSet getForceLoadedChunks() {
        return this.ticketStorage.getForceLoadedChunks();
    }
    
    public void move(final ServerPlayer player) {
        if (!player.isRemoved()) {
            this.chunkMap.move(player);
            if (this.level.isLocatorBarEnabled && player.isReceivingWaypoints()) {
                this.level.getWaypointManager().updatePlayer(player);
            }
        }
    }
    
    public void removeEntity(final Entity entity) {
        this.chunkMap.removeEntity(entity);
    }
    
    public void addEntity(final Entity entity) {
        this.chunkMap.addEntity(entity);
    }
    
    public void sendToTrackingPlayersAndSelf(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        this.chunkMap.sendToTrackingPlayersAndSelf(entity, packet);
    }
    
    public void sendToTrackingPlayers(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        this.chunkMap.sendToTrackingPlayers(entity, packet);
    }
    
    public void setViewDistance(final int viewDistance) {
        this.chunkMap.setServerViewDistance(viewDistance);
    }
    
    public void setSendViewDistance(final int viewDistance) {
        this.level.moonrise$getPlayerChunkLoader().setSendDistance(viewDistance);
    }
    
    public void setSimulationDistance(final int simulationDistance) {
        this.distanceManager.updateSimulationDistance(simulationDistance);
    }
    
    @Override
    public void setSpawnSettings(final boolean spawnSettings) {
        this.setSpawnSettings(spawnSettings, this.spawnFriendlies);
    }
    
    public void setSpawnSettings(final boolean spawnSettings, final boolean spawnFriendlies) {
        this.spawnEnemies = spawnSettings;
        this.spawnFriendlies = spawnFriendlies;
    }
    
    public String getChunkDebugData(final ChunkPos chunkPos) {
        return this.chunkMap.getChunkDebugData(chunkPos);
    }
    
    public DimensionDataStorage getDataStorage() {
        return this.dataStorage;
    }
    
    public PoiManager getPoiManager() {
        return this.chunkMap.getPoiManager();
    }
    
    public ChunkScanAccess chunkScanner() {
        return this.chunkMap.chunkScanner();
    }
    
    @VisibleForDebug
    public NaturalSpawner.SpawnState getLastSpawnState() {
        return this.lastSpawnState;
    }
    
    public void deactivateTicketsOnClosing() {
        this.ticketStorage.deactivateTicketsOnClosing();
    }
    
    public void onChunkReadyToSend(final ChunkHolder chunkHolder) {
        if (chunkHolder.hasChangesToBroadcast()) {
            this.chunkHoldersToBroadcast.add(chunkHolder);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public final class MainThreadExecutor extends BlockableEventLoop<Runnable>
    {
        MainThreadExecutor(final Level level) {
            super("Chunk source main thread executor for " + String.valueOf(level.dimension().identifier()));
        }
        
        @Override
        public void managedBlock(final BooleanSupplier isDone) {
            super.managedBlock(() -> MinecraftServer.throwIfFatalException() && isDone.getAsBoolean());
        }
        
        @Override
        public Runnable wrapRunnable(final Runnable runnable) {
            return runnable;
        }
        
        @Override
        protected boolean shouldRun(final Runnable runnable) {
            return true;
        }
        
        @Override
        protected boolean scheduleExecutables() {
            return true;
        }
        
        @Override
        protected Thread getRunningThread() {
            return ServerChunkCache.this.mainThread;
        }
        
        @Override
        protected void doRunTask(final Runnable task) {
            super.doRunTask(task);
        }
        
        @Override
        public boolean pollTask() {
            final ServerChunkCache serverChunkCache = ServerChunkCache.this;
            return serverChunkCache.runDistanceManagerUpdates() || (super.pollTask() | serverChunkCache.level.moonrise$getChunkTaskScheduler().executeMainThreadTask());
        }
    }
}
