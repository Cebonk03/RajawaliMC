package net.minecraft.server.level;

import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemServerChunkCache;
import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.util.thread.Threads;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.bukkit.entity.SpawnCategory;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class ServerChunkCache extends ChunkSource implements ChunkSystemServerChunkCache {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final DistanceManager distanceManager;
   private final ServerLevel level;
   public final Thread mainThread;
   final ThreadedLevelLightEngine lightEngine;
   public final ServerChunkCache.MainThreadExecutor mainThreadProcessor;
   public final ChunkMap chunkMap;
   private final DimensionDataStorage dataStorage;
   private final TicketStorage ticketStorage;
   private long lastInhabitedUpdate;
   public boolean spawnEnemies = true;
   public boolean spawnFriendlies = true;
   private static final int CACHE_SIZE = 4;
   private final long[] lastChunkPos = new long[4];
   private final @Nullable ChunkStatus[] lastChunkStatus = new ChunkStatus[4];
   private final @Nullable ChunkAccess[] lastChunk = new ChunkAccess[4];
   private final List<LevelChunk> spawningChunks = ReferenceArrayList.wrap(new LevelChunk[0]);
   private final Set<ChunkHolder> chunkHoldersToBroadcast = new ReferenceOpenHashSet<>();
   @VisibleForDebug
   private volatile NaturalSpawner.@Nullable SpawnState lastSpawnState;
   public final ConcurrentLong2ReferenceChainedHashTable<LevelChunk> fullChunks = new ConcurrentLong2ReferenceChainedHashTable<>();
   long chunkFutureAwaitCounter;
   private final SimpleThreadUnsafeRandom shuffleRandom = new SimpleThreadUnsafeRandom(0L);
   public boolean firstRunSpawnCounts = true;
   public final AtomicBoolean spawnCountsReady = new AtomicBoolean(false);

   public int getFullChunksCount() {
      return this.fullChunks.size();
   }

   @Override
   public final void moonrise$setFullChunk(int chunkX, int chunkZ, LevelChunk chunk) {
      long key = CoordinateUtils.getChunkKey(chunkX, chunkZ);
      if (chunk == null) {
         this.fullChunks.remove(key);
      } else {
         this.fullChunks.put(key, chunk);
      }
   }

   @Override
   public final LevelChunk moonrise$getFullChunkIfLoaded(int chunkX, int chunkZ) {
      return this.fullChunks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
   }

   private ChunkAccess syncLoad(int chunkX, int chunkZ, ChunkStatus toStatus) {
      ChunkTaskScheduler chunkTaskScheduler = this.level.moonrise$getChunkTaskScheduler();
      CompletableFuture<ChunkAccess> completable = new CompletableFuture<>();
      chunkTaskScheduler.scheduleChunkLoad(chunkX, chunkZ, toStatus, true, Priority.BLOCKING, completable::complete);
      if (!completable.isDone() && chunkTaskScheduler.hasShutdown()) {
         throw new IllegalStateException(
            "Chunk system has shut down, cannot process chunk requests in world '"
               + WorldUtil.getWorldName(this.level)
               + "' at ("
               + chunkX
               + ","
               + chunkZ
               + ") status: "
               + toStatus
         );
      }

      if (TickThread.isTickThreadFor(this.level, chunkX, chunkZ)) {
         ChunkTaskScheduler.pushChunkWait(this.level, chunkX, chunkZ);
         this.mainThreadProcessor.managedBlock(completable::isDone);
         ChunkTaskScheduler.popChunkWait();
      }

      ChunkAccess ret = completable.join();
      if (ret == null) {
         throw new IllegalStateException("Chunk not loaded when requested");
      } else {
         return ret;
      }
   }

   private ChunkAccess getChunkFallback(int chunkX, int chunkZ, ChunkStatus toStatus, boolean load) {
      ChunkTaskScheduler chunkTaskScheduler = this.level.moonrise$getChunkTaskScheduler();
      ChunkHolderManager chunkHolderManager = chunkTaskScheduler.chunkHolderManager;
      NewChunkHolder currentChunk = chunkHolderManager.getChunkHolder(CoordinateUtils.getChunkKey(chunkX, chunkZ));
      ChunkAccess ifPresent = currentChunk == null ? null : currentChunk.getChunkIfPresent(toStatus);
      if (ifPresent == null || toStatus == ChunkStatus.FULL && !currentChunk.isFullChunkReady()) {
         PlatformHooks platformHooks = PlatformHooks.get();
         if (platformHooks.hasCurrentlyLoadingChunk() && currentChunk != null) {
            ChunkAccess loading = platformHooks.getCurrentlyLoadingChunk(currentChunk.vanillaChunkHolder);
            if (loading != null && TickThread.isTickThread()) {
               return loading;
            }
         }

         return load ? this.syncLoad(chunkX, chunkZ, toStatus) : null;
      } else {
         return ifPresent;
      }
   }

   private void iterateTickingChunksFaster() {
      ServerLevel world = this.level;
      int randomTickSpeed = world.getGameRules().get(GameRules.RANDOM_TICK_SPEED);
      if (randomTickSpeed > 0) {
         ReferenceList<LevelChunk> entityTickingChunks = world.moonrise$getEntityTickingChunks();
         LevelChunk[] raw = entityTickingChunks.getRawDataUnchecked();
         int size = entityTickingChunks.size();

         for (int i = 0; i < size; i++) {
            LevelChunk levelChunk = raw[i];
            if (levelChunk != null) {
               world.tickChunk(levelChunk, randomTickSpeed);
            }

            if (!UniverseConfig.enableParallelWorldTicking && (i & 7) == 0) {
               this.level.getServer().moonrise$executeMidTickTasks();
            }
         }
      }
   }

   public ServerChunkCache(
      ServerLevel level,
      LevelStorageSource.LevelStorageAccess levelStorageAccess,
      DataFixer fixerUpper,
      StructureTemplateManager structureManager,
      Executor dispatcher,
      ChunkGenerator generator,
      int viewDistance,
      int simulationDistance,
      boolean sync,
      ChunkStatusUpdateListener chunkStatusListener,
      Supplier<DimensionDataStorage> overworldDataStorage
   ) {
      this.level = level;
      this.mainThreadProcessor = new ServerChunkCache.MainThreadExecutor(level);
      this.mainThread = Thread.currentThread();
      Path path = levelStorageAccess.getDimensionPath(level.dimension()).resolve("data");

      try {
         FileUtil.createDirectoriesSafe(path);
      } catch (IOException var14) {
         LOGGER.error("Failed to create dimension data storage directory", var14);
      }

      this.dataStorage = new DimensionDataStorage(path, fixerUpper, level.registryAccess());
      this.ticketStorage = this.dataStorage.computeIfAbsent(TicketStorage.TYPE);
      this.chunkMap = new ChunkMap(
         level,
         levelStorageAccess,
         fixerUpper,
         structureManager,
         dispatcher,
         this.mainThreadProcessor,
         this,
         generator,
         chunkStatusListener,
         overworldDataStorage,
         this.ticketStorage,
         viewDistance,
         sync
      );
      this.lightEngine = this.chunkMap.getLightEngine();
      this.distanceManager = this.chunkMap.getDistanceManager();
      this.distanceManager.updateSimulationDistance(simulationDistance);
      this.clearCache();
   }

   public boolean isChunkLoaded(int chunkX, int chunkZ) {
      ChunkHolder chunk = this.chunkMap.getUpdatingChunkIfPresent(ChunkPos.asLong(chunkX, chunkZ));
      return chunk == null ? false : chunk.getFullChunkNow() != null;
   }

   public @Nullable ChunkAccess getChunkAtImmediately(int x, int z) {
      ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
      return holder == null ? null : holder.getLatestChunk();
   }

   public void addTicketAtLevel(TicketType ticketType, ChunkPos chunkPos, int ticketLevel) {
      this.ticketStorage.addTicket(new Ticket(ticketType, ticketLevel), chunkPos);
   }

   public void removeTicketAtLevel(TicketType ticketType, ChunkPos chunkPos, int ticketLevel) {
      this.ticketStorage.removeTicket(new Ticket(ticketType, ticketLevel), chunkPos);
   }

   public @Nullable LevelChunk getChunkAtIfCachedImmediately(int x, int z) {
      long k = ChunkPos.asLong(x, z);
      ChunkHolder playerChunk = this.getVisibleChunkIfPresent(k);
      return playerChunk == null ? null : playerChunk.getFullChunkNowUnchecked();
   }

   public @Nullable LevelChunk getChunkAtIfLoadedImmediately(int x, int z) {
      return this.fullChunks.get(ChunkPos.asLong(x, z));
   }

   public ThreadedLevelLightEngine getLightEngine() {
      return this.lightEngine;
   }

   private @Nullable ChunkHolder getVisibleChunkIfPresent(long chunkPos) {
      return this.chunkMap.getVisibleChunkIfPresent(chunkPos);
   }

   private void storeInCache(long chunkPos, @Nullable ChunkAccess chunk, ChunkStatus chunkStatus) {
      for (int i = 3; i > 0; i--) {
         this.lastChunkPos[i] = this.lastChunkPos[i - 1];
         this.lastChunkStatus[i] = this.lastChunkStatus[i - 1];
         this.lastChunk[i] = this.lastChunk[i - 1];
      }

      this.lastChunkPos[0] = chunkPos;
      this.lastChunkStatus[0] = chunkStatus;
      this.lastChunk[0] = chunk;
   }

   @Override
   public @Nullable ChunkAccess getChunk(int x, int z, ChunkStatus chunkStatus, boolean requireChunk) {
      if (chunkStatus == ChunkStatus.FULL) {
         LevelChunk ret = this.fullChunks.get(CoordinateUtils.getChunkKey(x, z));
         if (ret != null) {
            return ret;
         } else {
            return requireChunk ? this.getChunkFallback(x, z, chunkStatus, requireChunk) : null;
         }
      } else {
         return this.getChunkFallback(x, z, chunkStatus, requireChunk);
      }
   }

   @Override
   public @Nullable LevelChunk getChunkNow(int chunkX, int chunkZ) {
      LevelChunk ret = this.fullChunks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
      if (!PlatformHooks.get().hasCurrentlyLoadingChunk()) {
         return ret;
      } else if (ret == null && TickThread.isTickThread()) {
         NewChunkHolder holder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
         return holder == null ? ret : PlatformHooks.get().getCurrentlyLoadingChunk(holder.vanillaChunkHolder);
      } else {
         return ret;
      }
   }

   private void clearCache() {
      Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
      Arrays.fill(this.lastChunkStatus, null);
      Arrays.fill(this.lastChunk, null);
   }

   public CompletableFuture<ChunkResult<ChunkAccess>> getChunkFuture(int x, int z, ChunkStatus chunkStatus, boolean requireChunk) {
      boolean flag = Thread.currentThread() == this.mainThread;
      CompletableFuture<ChunkResult<ChunkAccess>> chunkFutureMainThread;
      if (flag) {
         chunkFutureMainThread = this.getChunkFutureMainThread(x, z, chunkStatus, requireChunk);
         this.mainThreadProcessor.managedBlock(chunkFutureMainThread::isDone);
      } else {
         chunkFutureMainThread = CompletableFuture.<CompletableFuture<ChunkResult<ChunkAccess>>>supplyAsync(
               () -> this.getChunkFutureMainThread(x, z, chunkStatus, requireChunk), this.mainThreadProcessor
            )
            .thenCompose(future -> (CompletionStage<ChunkResult<ChunkAccess>>)future);
      }

      return chunkFutureMainThread;
   }

   private CompletableFuture<ChunkResult<ChunkAccess>> getChunkFutureMainThread(int x, int z, ChunkStatus chunkStatus, boolean requireChunk) {
      TickThread.ensureTickThread(this.level, x, z, "Scheduling chunk load off-main");
      int minLevel = ChunkLevel.byStatus(chunkStatus);
      NewChunkHolder chunkHolder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(x, z);
      boolean needsFullScheduling = chunkStatus == ChunkStatus.FULL && (chunkHolder == null || !chunkHolder.getChunkStatus().isOrAfterFull);
      if ((chunkHolder == null || chunkHolder.getTicketLevel() > minLevel || needsFullScheduling) && !requireChunk) {
         return GenerationChunkHolder.UNLOADED_CHUNK_FUTURE;
      }

      ChunkAccess ifPresent = chunkHolder == null ? null : chunkHolder.getChunkIfPresent(chunkStatus);
      if (!needsFullScheduling && ifPresent != null) {
         return CompletableFuture.completedFuture(ChunkResult.of(ifPresent));
      }

      CompletableFuture<ChunkResult<ChunkAccess>> ret = new CompletableFuture<>();
      Consumer<ChunkAccess> complete = chunk -> {
         if (chunk == null) {
            ret.complete(GenerationChunkHolder.UNLOADED_CHUNK);
         } else {
            ret.complete(ChunkResult.of(chunk));
         }
      };
      this.level.moonrise$getChunkTaskScheduler().scheduleChunkLoad(x, z, chunkStatus, true, Priority.HIGHER, complete);
      return ret;
   }

   @Override
   public boolean hasChunk(int x, int z) {
      return this.getChunkNow(x, z) != null;
   }

   @Override
   public @Nullable LightChunk getChunkForLighting(int chunkX, int chunkZ) {
      NewChunkHolder newChunkHolder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
      return newChunkHolder == null ? null : newChunkHolder.getChunkIfPresentUnchecked(ChunkStatus.INITIALIZE_LIGHT.getParent());
   }

   public Level getLevel() {
      return this.level;
   }

   public boolean pollTask() {
      return this.mainThreadProcessor.pollTask();
   }

   public boolean runDistanceManagerUpdates() {
      return this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates();
   }

   public boolean isPositionTicking(long chunkPos) {
      NewChunkHolder newChunkHolder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
      return newChunkHolder != null && newChunkHolder.isTickingReady();
   }

   public void save(boolean flush) {
      this.chunkMap.saveAllChunks(flush);
   }

   @Override
   public void close() throws IOException {
      this.close(true);
   }

   public void close(boolean save) throws IOException {
      this.dataStorage.close();
      this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.close(save, true);
   }

   public void purgeUnload() {
   }

   @Override
   public void tick(BooleanSupplier hasTimeLeft, boolean tickChunks) {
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
         for (ServerPlayer player : this.level.players) {
            for (int ii = 0; ii < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ii++) {
               player.mobCounts[ii] = 0;
               int newBackoff = player.mobBackoffCounts[ii] - 1;
               if (newBackoff < 0) {
                  newBackoff = 0;
               }

               player.mobBackoffCounts[ii] = newBackoff;
            }
         }
      }

      long gameTime = this.level.getGameTime();
      long l = gameTime - this.lastInhabitedUpdate;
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
            int mapped = this.distanceManager.getNaturalSpawnChunkCount();
            Entity[] entities = this.level.moonrise$getEntityLookup().all();
            Threads.MOB_SPAWN_EXECUTOR.submit(() -> {
               this.lastSpawnState = NaturalSpawner.createState(mapped, entities, this.level);
               this.spawnCountsReady.set(true);
            });
         }
      }
   }

   private void broadcastChangedChunks(ProfilerFiller profiler) {
      for (ChunkHolder chunkHolder : this.chunkHoldersToBroadcast) {
         LevelChunk tickingChunk = chunkHolder.getChunkToSend();
         if (tickingChunk != null) {
            chunkHolder.broadcastChanges(tickingChunk);
         }
      }

      this.chunkHoldersToBroadcast.clear();
   }

   private void tickChunks(ProfilerFiller profiler, long timeInhabited) {
      boolean flag = this.level.getGameRules().get(GameRules.SPAWN_MOBS) && !this.level.players().isEmpty();
      if (!UniverseConfig.disableSpawnerChunkTickIteration) {
         int naturalSpawnChunkCount = this.distanceManager.getNaturalSpawnChunkCount();
         if ((this.spawnFriendlies || this.spawnEnemies) && this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
            if (!UniverseConfig.enableAsynchronousMobSpawning) {
               for (ServerPlayer player : this.level.players) {
                  for (int ii = 0; ii < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ii++) {
                     player.mobCounts[ii] = 0;
                     int newBackoff = player.mobBackoffCounts[ii] - 1;
                     if (newBackoff < 0) {
                        newBackoff = 0;
                     }

                     player.mobBackoffCounts[ii] = newBackoff;
                  }
               }

               this.lastSpawnState = NaturalSpawner.createState(
                  naturalSpawnChunkCount, this.level.moonrise$getEntityLookup().all(), this::getFullChunk, null, true
               );
            }
         } else {
            this.lastSpawnState = NaturalSpawner.createState(
               naturalSpawnChunkCount,
               this.level.moonrise$getEntityLookup().all(),
               this::getFullChunk,
               !this.level.paperConfig().entities.spawning.perPlayerMobSpawns ? new LocalMobCapCalculator(this.chunkMap) : null,
               false
            );
            this.spawnCountsReady.set(true);
         }

         List<MobCategory> filteredSpawningCategories;
         if (flag && (this.spawnEnemies || this.spawnFriendlies)) {
            for (ServerPlayer entityPlayer : this.level.players()) {
               int chunkRange = Math.min(this.level.spigotConfig.mobSpawnRange, entityPlayer.getBukkitEntity().getViewDistance());
               chunkRange = Math.min(chunkRange, 8);
               entityPlayer.playerNaturallySpawnedEvent = new PlayerNaturallySpawnCreaturesEvent(entityPlayer.getBukkitEntity(), (byte)chunkRange);
               entityPlayer.playerNaturallySpawnedEvent.callEvent();
               this.level.natureSpawnChunkMap.addPlayer(entityPlayer);
            }

            boolean flag1 = this.level.ticksPerSpawnCategory[SpawnCategory.ANIMAL.ordinal()] != 0L
               && this.level.getGameTime() % this.level.ticksPerSpawnCategory[SpawnCategory.ANIMAL.ordinal()] == 0L;
            filteredSpawningCategories = NaturalSpawner.getFilteredSpawningCategories(
               this.lastSpawnState, this.spawnFriendlies, this.spawnEnemies, flag1, this.level
            );
         } else {
            filteredSpawningCategories = List.of();
         }

         ReferenceArrayList<LevelChunk> list = (ReferenceArrayList<LevelChunk>)this.spawningChunks;

         try {
            if (!UniverseConfig.enableAsynchronousMobSpawning || this.spawnCountsReady.get()) {
               NaturalSpawner.SpawnState currentState = this.lastSpawnState;
               if (currentState != null) {
                  currentState.applyPerPlayerMobCount(this.level);
                  this.level.natureSpawnChunkMap.build();
                  ReferenceList<LevelChunk> chunks = this.level.moonrise$getEntityTickingChunks();
                  if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                     LevelChunk[] raw = chunks.getRawDataUnchecked();
                     int itr = 0;

                     for (int length = chunks.size(); itr < length; itr++) {
                        LevelChunk chunk = raw[itr];
                        if (chunk != null && this.level.natureSpawnChunkMap.contains(chunk.locX, chunk.locZ)) {
                           list.add(chunk);
                        }
                     }

                     this.shuffleRandom.setSeed(this.level.random.nextLong());
                     Util.shuffle(list, this.shuffleRandom);
                     LevelChunk[] spawningChunks = list.elements();
                     int itrx = 0;

                     for (int len = list.size(); itrx < len; itrx++) {
                        this.tickSpawningChunk(spawningChunks[itrx], timeInhabited, filteredSpawningCategories, currentState);
                     }
                  } else {
                     LevelChunk[] spawningChunks = chunks.getRawDataUnchecked();
                     int itr = 0;

                     for (int len = chunks.size(); itr < len; itr++) {
                        LevelChunk spawningChunk = spawningChunks[itr];
                        if (spawningChunk != null && this.level.natureSpawnChunkMap.contains(spawningChunk.locX, spawningChunk.locZ)) {
                           this.tickSpawningChunk(spawningChunks[itr], timeInhabited, filteredSpawningCategories, currentState);
                        }
                     }
                  }
               }
            }
         } finally {
            this.level.natureSpawnChunkMap.clear();
            list.clear();
         }
      } else if (!this.spawningChunks.isEmpty()) {
         this.spawningChunks.clear();
      }

      if (!UniverseConfig.disableChunkTicking) {
         this.iterateTickingChunksFaster();
      }

      if (flag) {
         this.level.tickCustomSpawners(this.spawnEnemies);
      }
   }

   private void tickSpawningChunk(LevelChunk chunk, long timeInhabited, List<MobCategory> spawnCategories, NaturalSpawner.SpawnState spawnState) {
      chunk.incrementInhabitedTime(timeInhabited);
      this.level.tickThunder(chunk);
      if (!spawnCategories.isEmpty() && this.level.getWorldBorder().isWithinBounds(chunk)) {
         NaturalSpawner.spawnForChunk(this.level, chunk, spawnState, spawnCategories);
      }
   }

   private void getFullChunk(long chunkPos, Consumer<LevelChunk> fullChunkGetter) {
      LevelChunk fullChunk = this.fullChunks.get(chunkPos);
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

   public void blockChanged(BlockPos pos) {
      int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
      int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
      ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(ChunkPos.asLong(sectionPosX, sectionPosZ));
      if (visibleChunkIfPresent != null && visibleChunkIfPresent.blockChanged(pos)) {
         this.chunkHoldersToBroadcast.add(visibleChunkIfPresent);
      }
   }

   @Override
   public void onLightUpdate(LightLayer lightLayer, SectionPos pos) {
      this.mainThreadProcessor.execute(() -> {
         ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(pos.chunk().toLong());
         if (visibleChunkIfPresent != null && visibleChunkIfPresent.sectionLightChanged(lightLayer, pos.y())) {
            this.chunkHoldersToBroadcast.add(visibleChunkIfPresent);
         }
      });
   }

   public boolean hasActiveTickets() {
      return this.ticketStorage.shouldKeepDimensionActive();
   }

   public void addTicket(Ticket ticket, ChunkPos chunkPos) {
      this.ticketStorage.addTicket(ticket, chunkPos);
   }

   public CompletableFuture<?> addTicketAndLoadWithRadius(TicketType ticketType, ChunkPos chunkPos, int radius) {
      return this.level
         .moonrise$getChunkTaskScheduler()
         .chunkHolderManager
         .addTicketAndLoadWithRadius(ticketType, chunkPos, radius, ChunkStatus.FULL, Priority.NORMAL);
   }

   public void addTicketWithRadius(TicketType ticketType, ChunkPos chunkPos, int radius) {
      this.ticketStorage.addTicketWithRadius(ticketType, chunkPos, radius);
   }

   public void removeTicketWithRadius(TicketType ticketType, ChunkPos chunkPos, int radius) {
      this.ticketStorage.removeTicketWithRadius(ticketType, chunkPos, radius);
   }

   @Override
   public boolean updateChunkForced(ChunkPos chunkPos, boolean add) {
      return this.ticketStorage.updateChunkForced(chunkPos, add);
   }

   @Override
   public LongSet getForceLoadedChunks() {
      return this.ticketStorage.getForceLoadedChunks();
   }

   public void move(ServerPlayer player) {
      if (!player.isRemoved()) {
         this.chunkMap.move(player);
         if (this.level.isLocatorBarEnabled && player.isReceivingWaypoints()) {
            this.level.getWaypointManager().updatePlayer(player);
         }
      }
   }

   public void removeEntity(Entity entity) {
      this.chunkMap.removeEntity(entity);
   }

   public void addEntity(Entity entity) {
      this.chunkMap.addEntity(entity);
   }

   public void sendToTrackingPlayersAndSelf(Entity entity, Packet<? super ClientGamePacketListener> packet) {
      this.chunkMap.sendToTrackingPlayersAndSelf(entity, packet);
   }

   public void sendToTrackingPlayers(Entity entity, Packet<? super ClientGamePacketListener> packet) {
      this.chunkMap.sendToTrackingPlayers(entity, packet);
   }

   public void setViewDistance(int viewDistance) {
      this.chunkMap.setServerViewDistance(viewDistance);
   }

   public void setSendViewDistance(int viewDistance) {
      this.level.moonrise$getPlayerChunkLoader().setSendDistance(viewDistance);
   }

   public void setSimulationDistance(int simulationDistance) {
      this.distanceManager.updateSimulationDistance(simulationDistance);
   }

   @Override
   public void setSpawnSettings(boolean spawnSettings) {
      this.setSpawnSettings(spawnSettings, this.spawnFriendlies);
   }

   public void setSpawnSettings(boolean spawnSettings, boolean spawnFriendlies) {
      this.spawnEnemies = spawnSettings;
      this.spawnFriendlies = spawnFriendlies;
   }

   public String getChunkDebugData(ChunkPos chunkPos) {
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
   public NaturalSpawner.@Nullable SpawnState getLastSpawnState() {
      return this.lastSpawnState;
   }

   public void deactivateTicketsOnClosing() {
      this.ticketStorage.deactivateTicketsOnClosing();
   }

   public void onChunkReadyToSend(ChunkHolder chunkHolder) {
      if (chunkHolder.hasChangesToBroadcast()) {
         this.chunkHoldersToBroadcast.add(chunkHolder);
      }
   }

   public final class MainThreadExecutor extends BlockableEventLoop<Runnable> {
      MainThreadExecutor(final Level level) {
         super("Chunk source main thread executor for " + level.dimension().identifier());
      }

      @Override
      public void managedBlock(BooleanSupplier isDone) {
         super.managedBlock(() -> MinecraftServer.throwIfFatalException() && isDone.getAsBoolean());
      }

      @Override
      public Runnable wrapRunnable(Runnable runnable) {
         return runnable;
      }

      @Override
      protected boolean shouldRun(Runnable runnable) {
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
      protected void doRunTask(Runnable task) {
         super.doRunTask(task);
      }

      @Override
      public boolean pollTask() {
         ServerChunkCache serverChunkCache = ServerChunkCache.this;
         return serverChunkCache.runDistanceManagerUpdates()
            ? true
            : super.pollTask() | serverChunkCache.level.moonrise$getChunkTaskScheduler().executeMainThreadTask();
      }
   }
}
