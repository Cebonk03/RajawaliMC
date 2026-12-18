// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.google.common.collect.ImmutableList;
import org.bukkit.entity.Player;
import io.papermc.paper.event.player.PlayerTrackEntityEvent;
import ca.spottedleaf.moonrise.common.util.TickThread;
import java.util.Collection;
import java.util.Arrays;
import com.universeprojects.api.entity.AbstractInjectedServerEntity;
import ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager;
import java.util.ArrayDeque;
import java.util.Queue;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Pair;
import com.universeprojects.api.entity.impl.MovingFakeTrackedEntity;
import org.bukkit.Location;
import com.universeprojects.api.entity.impl.StaticFakeTrackedEntity;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.concurrent.CopyOnWriteArraySet;
import com.universeprojects.api.entity.AbstractServerEntity;
import net.minecraft.server.network.ServerPlayerConnection;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.Map;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import java.util.HashMap;
import java.util.function.Predicate;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import com.universeprojects.util.thread.Threads;
import com.universeprojects.config.UniverseConfig;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.entity.EntityType;
import org.spigotmc.TrackingRange;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import org.spigotmc.AsyncCatcher;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.SectionPos;
import java.util.ArrayList;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import java.util.Objects;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.Util;
import java.util.concurrent.CancellationException;
import java.util.Iterator;
import java.util.function.Function;
import net.minecraft.util.CsvOutput;
import java.io.Writer;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import net.minecraft.nbt.CompoundTag;
import java.util.Optional;
import net.minecraft.util.Mth;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import java.util.stream.Stream;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.nbt.NbtException;
import java.util.concurrent.CompletionException;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import java.util.function.Consumer;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.ReportedException;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import net.minecraft.world.entity.MobCategory;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.RegistryAccess;
import java.nio.file.Path;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.bukkit.craftbukkit.generator.CustomChunkGenerator;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.storage.DimensionDataStorage;
import java.util.function.Supplier;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LightChunkGetter;
import java.util.concurrent.Executor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.storage.LevelStorageSource;
import java.io.IOException;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import com.universeprojects.api.entity.AbstractFakeTrackedEntity;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.util.thread.BlockableEventLoop;
import org.slf4j.Logger;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.List;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemChunkMap;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;

public class ChunkMap extends SimpleRegionStorage implements ChunkHolder.PlayerProvider, GeneratingChunkMap, ChunkSystemChunkMap
{
    private static final ChunkResult<List<ChunkAccess>> UNLOADED_CHUNK_LIST_RESULT;
    private static final CompletableFuture<ChunkResult<List<ChunkAccess>>> UNLOADED_CHUNK_LIST_FUTURE;
    private static final byte CHUNK_TYPE_REPLACEABLE = -1;
    private static final byte CHUNK_TYPE_UNKNOWN = 0;
    private static final byte CHUNK_TYPE_FULL = 1;
    private static final Logger LOGGER;
    private static final int CHUNK_SAVED_PER_TICK = 200;
    private static final int CHUNK_SAVED_EAGERLY_PER_TICK = 20;
    private static final int EAGER_CHUNK_SAVE_COOLDOWN_IN_MILLIS = 10000;
    private static final int MAX_ACTIVE_CHUNK_WRITES = 128;
    public static final int MIN_VIEW_DISTANCE = 2;
    public static final int MAX_VIEW_DISTANCE = 32;
    public static final int FORCED_TICKET_LEVEL;
    public final ServerLevel level;
    private final ThreadedLevelLightEngine lightEngine;
    private final BlockableEventLoop<Runnable> mainThreadExecutor;
    private final RandomState randomState;
    private final ChunkGeneratorStructureState chunkGeneratorState;
    private final TicketStorage ticketStorage;
    private final PoiManager poiManager;
    public final LongSet toDrop;
    private boolean modified;
    private final ChunkStatusUpdateListener chunkStatusListener;
    public final DistanceManager distanceManager;
    private final String storageName;
    private final PlayerMap playerMap;
    public final Int2ObjectMap<TrackedEntity> entityMap;
    public final Int2ObjectMap<AbstractFakeTrackedEntity> fakeEntityMap;
    private final Long2ByteMap chunkTypeCache;
    public int serverViewDistance;
    public final WorldGenContext worldGenContext;
    public final CallbackExecutor callbackExecutor;
    
    public final ChunkHolder getUnloadingChunkHolder(final int chunkX, final int chunkZ) {
        return null;
    }
    
    @Override
    public final void moonrise$writeFinishCallback(final ChunkPos pos) throws IOException {
        this.markChunkDone(pos);
    }
    
    public ChunkMap(final ServerLevel level, final LevelStorageSource.LevelStorageAccess levelStorageAccess, final DataFixer fixerUpper, final StructureTemplateManager structureManager, final Executor dispatcher, final BlockableEventLoop<Runnable> mainThreadExecutor, final LightChunkGetter lightChunk, final ChunkGenerator generator, final ChunkStatusUpdateListener chunkStatusListener, final Supplier<DimensionDataStorage> overworldDataStorage, final TicketStorage ticketStorage, final int serverViewDistance, final boolean sync) {
        super(new RegionStorageInfo(levelStorageAccess.getLevelId(), level.dimension(), "chunk"), levelStorageAccess.getDimensionPath(level.dimension()).resolve("region"), fixerUpper, sync, DataFixTypes.CHUNK, LegacyStructureDataHandler.getLegacyTagFixer(level.dimension(), overworldDataStorage, fixerUpper));
        this.toDrop = new LongOpenHashSet();
        this.playerMap = new PlayerMap();
        this.entityMap = new Int2ObjectLinkedOpenHashMap<TrackedEntity>();
        this.fakeEntityMap = new Int2ObjectLinkedOpenHashMap<AbstractFakeTrackedEntity>();
        this.chunkTypeCache = new Long2ByteOpenHashMap();
        this.callbackExecutor = new CallbackExecutor();
        final Path dimensionPath = levelStorageAccess.getDimensionPath(level.dimension());
        this.storageName = dimensionPath.getFileName().toString();
        this.level = level;
        final RegistryAccess registryAccess = level.registryAccess();
        final long seed = level.getSeed();
        ChunkGenerator randomGenerator = generator;
        if (randomGenerator instanceof final CustomChunkGenerator customChunkGenerator) {
            randomGenerator = customChunkGenerator.getDelegate();
        }
        if (randomGenerator instanceof final NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
            this.randomState = RandomState.create(noiseBasedChunkGenerator.generatorSettings().value(), (HolderGetter<NormalNoise.NoiseParameters>)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.NOISE), seed);
        }
        else {
            this.randomState = RandomState.create(NoiseGeneratorSettings.dummy(), (HolderGetter<NormalNoise.NoiseParameters>)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.NOISE), seed);
        }
        this.chunkGeneratorState = generator.createState((HolderLookup<StructureSet>)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.STRUCTURE_SET), this.randomState, seed, level.spigotConfig);
        this.mainThreadExecutor = mainThreadExecutor;
        final ConsecutiveExecutor consecutiveExecutor = new ConsecutiveExecutor(dispatcher, "worldgen");
        this.chunkStatusListener = chunkStatusListener;
        final ConsecutiveExecutor consecutiveExecutor2 = new ConsecutiveExecutor(dispatcher, "light");
        this.lightEngine = new ThreadedLevelLightEngine(lightChunk, this, this.level.dimensionType().hasSkyLight(), consecutiveExecutor2, null);
        this.distanceManager = new DistanceManager(ticketStorage, dispatcher, mainThreadExecutor);
        this.ticketStorage = ticketStorage;
        this.poiManager = new PoiManager(new RegionStorageInfo(levelStorageAccess.getLevelId(), level.dimension(), "poi"), dimensionPath.resolve("poi"), fixerUpper, sync, registryAccess, level.getServer(), level);
        this.setServerViewDistance(serverViewDistance);
        this.worldGenContext = new WorldGenContext(level, generator, structureManager, this.lightEngine, null, this::setChunkUnsaved);
    }
    
    private void setChunkUnsaved(final ChunkPos chunkPos) {
    }
    
    public void updatePlayerMobTypeMap(final Entity entity) {
        if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
            return;
        }
        final int index = entity.getType().getCategory().ordinal();
        final ReferenceList<ServerPlayer> inRange = this.level.moonrise$getNearbyPlayers().getPlayers(entity.chunkPosition(), NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
        if (inRange == null) {
            return;
        }
        final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
        for (int i = 0, len = inRange.size(); i < len; ++i) {
            final int[] mobCounts = backingSet[i].mobCounts;
            final int n = index;
            ++mobCounts[n];
        }
    }
    
    public void updateFailurePlayerMobTypeMap(final int chunkX, final int chunkZ, final MobCategory mobCategory) {
        if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
            return;
        }
        final int idx = mobCategory.ordinal();
        final ReferenceList<ServerPlayer> inRange = this.level.moonrise$getNearbyPlayers().getPlayersByChunk(chunkX, chunkZ, NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
        if (inRange == null) {
            return;
        }
        final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
        for (int i = 0, len = inRange.size(); i < len; ++i) {
            final int[] mobBackoffCounts = backingSet[i].mobBackoffCounts;
            final int n = idx;
            ++mobBackoffCounts[n];
        }
    }
    
    public int getMobCountNear(final ServerPlayer player, final MobCategory mobCategory) {
        return player.mobCounts[mobCategory.ordinal()] + player.mobBackoffCounts[mobCategory.ordinal()];
    }
    
    protected ChunkGenerator generator() {
        return this.worldGenContext.generator();
    }
    
    protected ChunkGeneratorStructureState generatorState() {
        return this.chunkGeneratorState;
    }
    
    protected RandomState randomState() {
        return this.randomState;
    }
    
    public boolean isChunkTracked(final ServerPlayer player, final int x, final int z) {
        return this.level.moonrise$getPlayerChunkLoader().isChunkSent(player, x, z);
    }
    
    private boolean isChunkOnTrackedBorder(final ServerPlayer player, final int x, final int z) {
        return this.level.moonrise$getPlayerChunkLoader().isChunkSent(player, x, z, true);
    }
    
    protected ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }
    
    public ChunkHolder getUpdatingChunkIfPresent(final long chunkPos) {
        final NewChunkHolder holder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
        return (holder == null) ? null : holder.vanillaChunkHolder;
    }
    
    public ChunkHolder getVisibleChunkIfPresent(final long chunkPos) {
        final NewChunkHolder holder = this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
        return (holder == null) ? null : holder.vanillaChunkHolder;
    }
    
    public ChunkStatus getLatestStatus(final long chunkPos) {
        final ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(chunkPos);
        return (visibleChunkIfPresent != null) ? visibleChunkIfPresent.getLatestStatus() : null;
    }
    
    protected IntSupplier getChunkQueueLevel(final long chunkPos) {
        throw new UnsupportedOperationException();
    }
    
    public String getChunkDebugData(final ChunkPos pos) {
        final ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(pos.toLong());
        if (visibleChunkIfPresent == null) {
            return "null";
        }
        String string = "" + visibleChunkIfPresent.getTicketLevel();
        final ChunkStatus latestStatus = visibleChunkIfPresent.getLatestStatus();
        final ChunkAccess latestChunk = visibleChunkIfPresent.getLatestChunk();
        if (latestStatus != null) {
            string = string + "St: §" + latestStatus.getIndex() + String.valueOf(latestStatus) + "§r\n";
        }
        if (latestChunk != null) {
            string = string + "Ch: §" + latestChunk.getPersistedStatus().getIndex() + String.valueOf(latestChunk.getPersistedStatus()) + "§r\n";
        }
        final FullChunkStatus fullStatus = visibleChunkIfPresent.getFullStatus();
        string = string + "§" + fullStatus.ordinal() + String.valueOf(fullStatus);
        return string + "§r";
    }
    
    CompletableFuture<ChunkResult<List<ChunkAccess>>> getChunkRangeFuture(final ChunkHolder chunkHolder, final int range, final IntFunction<ChunkStatus> statusGetter) {
        throw new UnsupportedOperationException();
    }
    
    public ReportedException debugFuturesAndCreateReportedException(final IllegalStateException exception, final String details) {
        final StringBuilder stringBuilder = new StringBuilder();
        final Consumer<ChunkHolder> consumer = chunk -> chunk.getAllFutures().forEach(pair -> {
            final ChunkStatus chunkStatus = pair.getFirst();
            final CompletableFuture<ChunkResult<ChunkAccess>> completableFuture = pair.getSecond();
            if (completableFuture != null && completableFuture.isDone() && completableFuture.join() == null) {
                stringBuilder.append(chunk.getPos()).append(" - status: ").append(chunkStatus).append(" future: ").append(completableFuture).append(System.lineSeparator());
            }
        });
        stringBuilder.append("Updating:").append(System.lineSeparator());
        PlatformHooks.get().getUpdatingChunkHolders(this.level).forEach(consumer);
        stringBuilder.append("Visible:").append(System.lineSeparator());
        PlatformHooks.get().getVisibleChunkHolders(this.level).forEach(consumer);
        final CrashReport crashReport = CrashReport.forThrowable(exception, "Chunk loading");
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk loading");
        crashReportCategory.setDetail("Details", details);
        crashReportCategory.setDetail("Futures", stringBuilder);
        return new ReportedException(crashReport);
    }
    
    public CompletableFuture<ChunkResult<LevelChunk>> prepareEntityTickingChunk(final ChunkHolder chunk) {
        throw new UnsupportedOperationException();
    }
    
    ChunkHolder updateChunkScheduling(final long chunkPos, final int newLevel, final ChunkHolder holder, final int oldLevel) {
        throw new UnsupportedOperationException();
    }
    
    private void onLevelChange(final ChunkPos chunkPos, final IntSupplier queueLevelGetter, final int ticketLevel, final IntConsumer queueLevelSetter) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void close() throws IOException {
        throw new UnsupportedOperationException("Use ServerChunkCache#close");
    }
    
    protected void saveAllChunks(final boolean flush) {
        this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(flush, false, false, false);
    }
    
    protected void tick(final BooleanSupplier hasMoreTime) {
        this.poiManager.tick(hasMoreTime);
        if (!this.level.noSave()) {
            this.processUnloads(hasMoreTime);
        }
    }
    
    public boolean hasWork() {
        throw new UnsupportedOperationException();
    }
    
    private void processUnloads(final BooleanSupplier hasMoreTime) {
        this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.processUnloads();
        this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.autoSave();
    }
    
    private void saveChunksEagerly(final BooleanSupplier hasMoreTime) {
        throw new UnsupportedOperationException();
    }
    
    private void scheduleUnload(final long chunkPos, final ChunkHolder chunkHolder) {
        throw new UnsupportedOperationException();
    }
    
    protected boolean promoteChunkMap() {
        throw new UnsupportedOperationException();
    }
    
    private CompletableFuture<ChunkAccess> scheduleChunkLoad(final ChunkPos chunkPos) {
        throw new UnsupportedOperationException();
    }
    
    private ChunkAccess handleChunkLoadFailure(final Throwable exception, final ChunkPos chunkPos) {
        Throwable cause;
        if (exception instanceof final CompletionException completionException) {
            cause = completionException.getCause();
        }
        else {
            cause = exception;
        }
        final Throwable throwable = cause;
        Throwable cause2;
        if (throwable instanceof final ReportedException reportedException) {
            cause2 = reportedException.getCause();
        }
        else {
            cause2 = throwable;
        }
        final Throwable throwable2 = cause2;
        final boolean flag = throwable2 instanceof Error;
        final boolean flag2 = throwable2 instanceof IOException || throwable2 instanceof NbtException;
        if (!flag) {
            if (!flag2) {}
            this.level.getServer().reportChunkLoadFailure(throwable2, this.storageInfo(), chunkPos);
            return this.createEmptyChunk(chunkPos);
        }
        final CrashReport crashReport = CrashReport.forThrowable(exception, "Exception loading chunk");
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk being loaded");
        crashReportCategory.setDetail("pos", chunkPos);
        this.markPositionReplaceable(chunkPos);
        throw new ReportedException(crashReport);
    }
    
    private ChunkAccess createEmptyChunk(final ChunkPos chunkPos) {
        this.markPositionReplaceable(chunkPos);
        return new ProtoChunk(chunkPos, UpgradeData.EMPTY, this.level, this.level.palettedContainerFactory(), null);
    }
    
    private void markPositionReplaceable(final ChunkPos chunkPos) {
        this.chunkTypeCache.put(chunkPos.toLong(), (byte)(-1));
    }
    
    private byte markPosition(final ChunkPos chunkPos, final ChunkType chunkType) {
        return this.chunkTypeCache.put(chunkPos.toLong(), (byte)((chunkType == ChunkType.PROTOCHUNK) ? -1 : 1));
    }
    
    @Override
    public GenerationChunkHolder acquireGeneration(final long chunkPos) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void releaseGeneration(final GenerationChunkHolder chunk) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public CompletableFuture<ChunkAccess> applyStep(final GenerationChunkHolder chunk, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public ChunkGenerationTask scheduleGenerationTask(final ChunkStatus targetStatus, final ChunkPos pos) {
        throw new UnsupportedOperationException();
    }
    
    private void runGenerationTask(final ChunkGenerationTask task) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void runGenerationTasks() {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<ChunkResult<LevelChunk>> prepareTickingChunk(final ChunkHolder holder) {
        throw new UnsupportedOperationException();
    }
    
    private void onChunkReadyToSend(final ChunkHolder chunkHolder, final LevelChunk chunk) {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<ChunkResult<LevelChunk>> prepareAccessibleChunk(final ChunkHolder chunk) {
        throw new UnsupportedOperationException();
    }
    
    Stream<ChunkHolder> allChunksWithAtLeastStatus(final ChunkStatus status) {
        final int i = ChunkLevel.byStatus(status);
        return this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getOldChunkHolders().stream().filter(holder -> holder.getTicketLevel() <= i);
    }
    
    private boolean saveChunkIfNeeded(final ChunkHolder chunk, final long gameTime) {
        throw new UnsupportedOperationException();
    }
    
    public boolean save(final ChunkAccess chunk) {
        throw new UnsupportedOperationException();
    }
    
    private boolean isExistingChunkFull(final ChunkPos chunkPos) {
        throw new UnsupportedOperationException();
    }
    
    public void setServerViewDistance(final int viewDistance) {
        final int clamped = Mth.clamp(viewDistance, 2, MoonriseConstants.MAX_VIEW_DISTANCE);
        if (clamped == this.serverViewDistance) {
            return;
        }
        this.serverViewDistance = clamped;
        this.level.moonrise$getPlayerChunkLoader().setLoadDistance(this.serverViewDistance + 1);
    }
    
    int getPlayerViewDistance(final ServerPlayer player) {
        return PlatformHooks.get().getSendViewDistance(player);
    }
    
    private void markChunkPendingToSend(final ServerPlayer player, final ChunkPos chunkPos) {
        throw new UnsupportedOperationException();
    }
    
    private static void markChunkPendingToSend(final ServerPlayer player, final LevelChunk chunk) {
        throw new UnsupportedOperationException();
    }
    
    private static void dropChunk(final ServerPlayer player, final ChunkPos chunkPos) {
    }
    
    @Override
    public CompletableFuture<Optional<CompoundTag>> read(final ChunkPos pos) {
        final CompletableFuture<Optional<CompoundTag>> ret = new CompletableFuture<Optional<CompoundTag>>();
        MoonriseRegionFileIO.loadDataAsync(this.level, pos.x, pos.z, MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, (data, thr) -> {
            if (thr != null) {
                ret.completeExceptionally(thr);
            }
            else {
                ret.complete(Optional.ofNullable(data));
            }
            return;
        }, false);
        return ret;
    }
    
    @Override
    public CompletableFuture<Void> write(final ChunkPos pos, final Supplier<CompoundTag> tag) {
        MoonriseRegionFileIO.scheduleSave(this.level, pos.x, pos.z, tag.get(), MoonriseRegionFileIO.RegionFileType.CHUNK_DATA);
        return null;
    }
    
    @Override
    public CompletableFuture<Void> synchronize(final boolean flush) {
        try {
            MoonriseRegionFileIO.flush(this.level);
            if (flush) {
                MoonriseRegionFileIO.flushRegionStorages(this.level);
            }
            return CompletableFuture.completedFuture((Void)null);
        }
        catch (final Exception ex) {
            return CompletableFuture.failedFuture(ex);
        }
    }
    
    public LevelChunk getChunkToSend(final long chunkPos) {
        final ChunkHolder visibleChunkIfPresent = this.getVisibleChunkIfPresent(chunkPos);
        return (visibleChunkIfPresent == null) ? null : visibleChunkIfPresent.getChunkToSend();
    }
    
    public int size() {
        return PlatformHooks.get().getVisibleChunkHolderCount(this.level);
    }
    
    public net.minecraft.server.level.DistanceManager getDistanceManager() {
        return this.distanceManager;
    }
    
    void dumpChunks(final Writer writer) throws IOException {
        final CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("z").addColumn("level").addColumn("in_memory").addColumn("status").addColumn("full_status").addColumn("accessible_ready").addColumn("ticking_ready").addColumn("entity_ticking_ready").addColumn("ticket").addColumn("spawning").addColumn("block_entity_count").addColumn("ticking_ticket").addColumn("ticking_level").addColumn("block_ticks").addColumn("fluid_ticks").build(writer);
        for (final ChunkHolder entry : PlatformHooks.get().getVisibleChunkHolders(this.level)) {
            final long longKey = entry.pos.toLong();
            final ChunkPos chunkPos = new ChunkPos(longKey);
            final ChunkHolder chunkHolder = entry;
            final Optional<ChunkAccess> optional = Optional.ofNullable(chunkHolder.getLatestChunk());
            final Optional<LevelChunk> optional2 = optional.flatMap(chunk -> (chunk instanceof LevelChunk) ? Optional.of(chunk) : Optional.empty());
            csvOutput.writeRow(chunkPos.x, chunkPos.z, chunkHolder.getTicketLevel(), optional.isPresent(), optional.map((Function<? super ChunkAccess, ?>)ChunkAccess::getPersistedStatus).orElse(null), optional2.map((Function<? super LevelChunk, ?>)LevelChunk::getFullStatus).orElse(null), printFuture(chunkHolder.getFullChunkFuture()), printFuture(chunkHolder.getTickingChunkFuture()), printFuture(chunkHolder.getEntityTickingChunkFuture()), this.ticketStorage.getTicketDebugString(longKey, false), this.anyPlayerCloseEnoughForSpawning(chunkPos), optional2.map(chunk -> chunk.getBlockEntities().size()).orElse(0), this.ticketStorage.getTicketDebugString(longKey, true), this.distanceManager.getChunkLevel(longKey, true), optional2.map(chunk -> chunk.getBlockTicks().count()).orElse(0), optional2.map(chunk -> chunk.getFluidTicks().count()).orElse(0));
        }
    }
    
    private static String printFuture(final CompletableFuture<ChunkResult<LevelChunk>> future) {
        try {
            final ChunkResult<LevelChunk> chunkResult = future.getNow(null);
            if (chunkResult != null) {
                return chunkResult.isSuccess() ? "done" : "unloaded";
            }
            return "not completed";
        }
        catch (final CompletionException var2) {
            return "failed " + var2.getCause().getMessage();
        }
        catch (final CancellationException var3) {
            return "cancelled";
        }
    }
    
    private CompletableFuture<Optional<CompoundTag>> readChunk(final ChunkPos pos) {
        return this.read(pos).thenApplyAsync(optional -> optional.map(this::upgradeChunkTag), Util.backgroundExecutor().forName("upgradeChunk"));
    }
    
    public CompoundTag upgradeChunkTag(final CompoundTag tag) {
        return this.upgradeChunkTag(tag, -1, getChunkDataFixContextTag(this.level.getTypeKey(), this.generator().getTypeNameForDataFixer()), this.level);
    }
    
    public static CompoundTag getChunkDataFixContextTag(final ResourceKey<LevelStem> stemKey, final Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> generator) {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("dimension", stemKey.identifier().toString());
        generator.ifPresent(resourceKey -> compoundTag.putString("generator", resourceKey.identifier().toString()));
        return compoundTag;
    }
    
    private boolean isChunkNearPlayer(final ChunkMap chunkMap, final ChunkPos chunkPos, final LevelChunk levelChunk) {
        final ChunkData chunkData = levelChunk.moonrise$getChunkHolder().holderData;
        final NearbyPlayers.TrackedChunk nearbyPlayers = chunkData.nearbyPlayers;
        if (nearbyPlayers == null) {
            return false;
        }
        final ReferenceList<ServerPlayer> players = nearbyPlayers.getPlayers(NearbyPlayers.NearbyMapType.SPAWN_RANGE);
        if (players == null) {
            return false;
        }
        final ServerPlayer[] raw = players.getRawDataUnchecked();
        final int len = players.size();
        Objects.checkFromIndexSize(0, len, raw.length);
        for (int i = 0; i < len; ++i) {
            final PlayerNaturallySpawnCreaturesEvent event = raw[i].playerNaturallySpawnedEvent;
            if (event != null) {
                if (!event.isCancelled()) {
                    final double blockRange = (event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4);
                    if (chunkMap.playerIsCloseEnoughForSpawning(raw[i], chunkPos, blockRange)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    void collectSpawningChunks(final List<LevelChunk> output) {
        final ReferenceList<LevelChunk> tickingChunks = this.level.moonrise$getPlayerTickingChunks();
        final LevelChunk[] raw = tickingChunks.getRawDataUnchecked();
        final int size = tickingChunks.size();
        Objects.checkFromToIndex(0, size, raw.length);
        for (final LevelChunk levelChunk : raw) {
            if (this.isChunkNearPlayer(this, levelChunk.getPos(), levelChunk)) {
                output.add(levelChunk);
            }
        }
    }
    
    void forEachBlockTickingChunk(final Consumer<LevelChunk> action) {
        this.distanceManager.forEachEntityTickingChunk(chunkPos -> {
            final ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(chunkPos);
            if (chunkHolder != null) {
                final LevelChunk tickingChunk = chunkHolder.getTickingChunk();
                if (tickingChunk != null) {
                    action.accept(tickingChunk);
                }
            }
        });
    }
    
    public boolean anyPlayerCloseEnoughForSpawning(final ChunkPos chunkPos) {
        return this.anyPlayerCloseEnoughForSpawning(chunkPos, false);
    }
    
    boolean anyPlayerCloseEnoughForSpawning(final ChunkPos chunkPos, final boolean reducedRange) {
        return this.anyPlayerCloseEnoughForSpawningInternal(chunkPos, reducedRange);
    }
    
    boolean anyPlayerCloseEnoughTo(final BlockPos pos, final int radius) {
        final Vec3 vec3 = new Vec3(pos);
        for (final ServerPlayer serverPlayer : this.playerMap.getAllPlayers()) {
            if (this.playerIsCloseEnoughTo(serverPlayer, vec3, radius)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean anyPlayerCloseEnoughForSpawningInternal(final ChunkPos chunkPos) {
        return this.anyPlayerCloseEnoughForSpawningInternal(chunkPos, false);
    }
    
    private boolean anyPlayerCloseEnoughForSpawningInternal(final ChunkPos chunkPos, final boolean reducedRange) {
        final ReferenceList<ServerPlayer> players = this.level.moonrise$getNearbyPlayers().getPlayers(chunkPos, NearbyPlayers.NearbyMapType.SPAWN_RANGE);
        if (players == null) {
            return false;
        }
        final ServerPlayer[] raw = players.getRawDataUnchecked();
        final int len = players.size();
        Objects.checkFromIndexSize(0, len, raw.length);
        for (final ServerPlayer serverPlayer : raw) {
            double blockRange = 16384.0;
            Label_0130: {
                if (reducedRange) {
                    final PlayerNaturallySpawnCreaturesEvent event = serverPlayer.playerNaturallySpawnedEvent;
                    if (event == null) {
                        break Label_0130;
                    }
                    if (event.isCancelled()) {
                        break Label_0130;
                    }
                    blockRange = (event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4);
                }
                if (this.playerIsCloseEnoughForSpawning(serverPlayer, chunkPos, blockRange)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public List<ServerPlayer> getPlayersCloseForSpawning(final ChunkPos chunkPos) {
        final ReferenceList<ServerPlayer> players = this.level.moonrise$getNearbyPlayers().getPlayers(chunkPos, NearbyPlayers.NearbyMapType.SPAWN_RANGE);
        if (players == null) {
            return new ArrayList<ServerPlayer>();
        }
        List<ServerPlayer> ret = null;
        final ServerPlayer[] raw = players.getRawDataUnchecked();
        final int len = players.size();
        Objects.checkFromIndexSize(0, len, raw.length);
        for (int i = 0; i < len; ++i) {
            final ServerPlayer player = raw[i];
            if (this.playerIsCloseEnoughForSpawning(player, chunkPos, 16384.0)) {
                if (ret == null) {
                    ret = new ArrayList<ServerPlayer>(len - i);
                    ret.add(player);
                }
                else {
                    ret.add(player);
                }
            }
        }
        return (ret == null) ? new ArrayList<ServerPlayer>() : ret;
    }
    
    public boolean playerIsCloseEnoughForSpawning(final ServerPlayer player, final ChunkPos chunkPos, final double range) {
        if (player.isSpectator()) {
            return false;
        }
        final double d = euclideanDistanceSquared(chunkPos, player.position());
        return d < range;
    }
    
    private boolean playerIsCloseEnoughTo(final ServerPlayer player, final Vec3 pos, final int radius) {
        if (player.isSpectator()) {
            return false;
        }
        final double d = player.position().distanceTo(pos);
        return d < radius;
    }
    
    private static double euclideanDistanceSquared(final ChunkPos chunkPos, final Vec3 pos) {
        final double d = SectionPos.sectionToBlockCoord(chunkPos.x, 8);
        final double d2 = SectionPos.sectionToBlockCoord(chunkPos.z, 8);
        final double d3 = d - pos.x;
        final double d4 = d2 - pos.z;
        return d3 * d3 + d4 * d4;
    }
    
    private boolean skipPlayer(final ServerPlayer player) {
        return player.isSpectator() && !this.level.getGameRules().get(GameRules.SPECTATORS_GENERATE_CHUNKS);
    }
    
    void updatePlayerStatus(final ServerPlayer player, final boolean track) {
        final boolean flag = this.skipPlayer(player);
        final boolean flag2 = this.playerMap.ignoredOrUnknown(player);
        if (track) {
            this.playerMap.addPlayer(player, flag);
            this.updatePlayerPos(player);
            if (!flag) {
                this.distanceManager.addPlayer(SectionPos.of(player), player);
                this.distanceManager.moonrise$addPlayer(player, SectionPos.of(player));
            }
            player.setChunkTrackingView(ChunkTrackingView.EMPTY);
            PlatformHooks.get().addPlayerToDistanceMaps(this.level, player);
        }
        else {
            final SectionPos lastSectionPos = player.getLastSectionPos();
            this.playerMap.removePlayer(player);
            if (!flag2) {
                this.distanceManager.removePlayer(lastSectionPos, player);
                this.distanceManager.moonrise$removePlayer(player, SectionPos.of(player));
            }
            PlatformHooks.get().removePlayerFromDistanceMaps(this.level, player);
        }
    }
    
    private void updatePlayerPos(final ServerPlayer player) {
        final SectionPos sectionPos = SectionPos.of(player);
        player.setLastSectionPos(sectionPos);
    }
    
    public void move(final ServerPlayer player) {
        final SectionPos lastSectionPos = player.getLastSectionPos();
        final SectionPos sectionPos = SectionPos.of(player);
        final boolean flag = this.playerMap.ignored(player);
        final boolean flag2 = this.skipPlayer(player);
        final boolean flag3 = lastSectionPos.asLong() != sectionPos.asLong();
        if (flag3 || flag != flag2) {
            this.updatePlayerPos(player);
            this.distanceManager.moonrise$updatePlayer(player, lastSectionPos, sectionPos, flag, flag2);
            if (!flag) {
                this.distanceManager.removePlayer(lastSectionPos, player);
            }
            if (!flag2) {
                this.distanceManager.addPlayer(sectionPos, player);
            }
            if (!flag && flag2) {
                this.playerMap.ignorePlayer(player);
            }
            if (flag && !flag2) {
                this.playerMap.unIgnorePlayer(player);
            }
        }
        PlatformHooks.get().updateMaps(this.level, player);
    }
    
    private void updateChunkTracking(final ServerPlayer player) {
        throw new UnsupportedOperationException();
    }
    
    private void applyChunkTrackingView(final ServerPlayer player, final ChunkTrackingView chunkTrackingView) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public List<ServerPlayer> getPlayers(final ChunkPos pos, final boolean boundaryOnly) {
        final ChunkHolder holder = this.getVisibleChunkIfPresent(pos.toLong());
        if (holder == null) {
            return new ArrayList<ServerPlayer>();
        }
        return holder.moonrise$getPlayers(boundaryOnly);
    }
    
    public void addEntity(final Entity entity) {
        AsyncCatcher.catchOp("entity track");
        if (!entity.valid || entity.level() != this.level || this.entityMap.containsKey(entity.getId())) {
            ChunkMap.LOGGER.error("Illegal ChunkMap::addEntity for world " + this.level.getWorld().getName() + ": " + String.valueOf(entity) + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
            return;
        }
        if (entity instanceof ServerPlayer && ((ServerPlayer)entity).suppressTrackerForLogin) {
            return;
        }
        if (!(entity instanceof EnderDragonPart)) {
            final EntityType<?> type = entity.getType();
            int i = type.clientTrackingRange() * 16;
            i = TrackingRange.getEntityTrackingRange(entity, i);
            if (i != 0) {
                final int updateInterval = type.updateInterval();
                if (this.entityMap.containsKey(entity.getId())) {
                    throw Util.pauseInIde(new IllegalStateException("Entity is already tracked!"));
                }
                final TrackedEntity trackedEntity = new TrackedEntity(entity, i, updateInterval, type.trackDeltas());
                this.entityMap.put(entity.getId(), trackedEntity);
                if (entity.moonrise$getTrackedEntity() != null) {
                    throw new IllegalStateException("Entity is already tracked");
                }
                entity.moonrise$setTrackedEntity(trackedEntity);
                trackedEntity.updatePlayers(this.level.players());
                if (entity instanceof final ServerPlayer serverPlayer) {
                    this.updatePlayerStatus(serverPlayer, true);
                    for (final TrackedEntity trackedEntity2 : this.entityMap.values()) {
                        if (trackedEntity2.entity != serverPlayer) {
                            trackedEntity2.updatePlayer(serverPlayer);
                        }
                    }
                }
            }
        }
    }
    
    protected void removeEntity(final Entity entity) {
        AsyncCatcher.catchOp("entity untrack");
        if (entity instanceof final ServerPlayer serverPlayer) {
            this.updatePlayerStatus(serverPlayer, false);
            for (final TrackedEntity trackedEntity : this.entityMap.values()) {
                trackedEntity.removePlayer(serverPlayer);
            }
            for (final AbstractFakeTrackedEntity fakeTrackedEntity : this.fakeEntityMap.values()) {
                fakeTrackedEntity.removePlayer(serverPlayer);
            }
        }
        final TrackedEntity trackedEntity2 = this.entityMap.remove(entity.getId());
        if (trackedEntity2 != null) {
            trackedEntity2.broadcastRemoved();
        }
        entity.moonrise$setTrackedEntity(null);
    }
    
    public void newTrackerTick() {
        for (final AbstractFakeTrackedEntity fakeTrackedEntity : this.fakeEntityMap.values()) {
            fakeTrackedEntity.updatePlayers(this.level.players());
            fakeTrackedEntity.serverEntity.sendChanges();
        }
        final ServerEntityLookup entityLookup = (ServerEntityLookup)this.level.moonrise$getEntityLookup();
        final ReferenceList<Entity> trackerEntities = entityLookup.trackerEntities;
        final Entity[] trackerEntitiesRaw = trackerEntities.getRawDataUnchecked();
        for (int i = 0, len = trackerEntities.size(); i < len; ++i) {
            final Entity entity = trackerEntitiesRaw[i];
            final TrackedEntity tracker = entity.moonrise$getTrackedEntity();
            if (tracker != null) {
                tracker.moonrise$tick(entity.moonrise$getChunkData().nearbyPlayers);
                if (tracker.moonrise$hasPlayers() || entity.moonrise$getChunkStatus().isOrAfter(FullChunkStatus.ENTITY_TICKING)) {
                    tracker.serverEntity.sendChanges();
                    tracker.tickInjectedEntities();
                }
            }
        }
    }
    
    protected void tick() {
        if (UniverseConfig.legacyTrackingOrder) {
            return;
        }
        if (UniverseConfig.enableAsynchronousTracker) {
            Thread.ofVirtual().name("universe-tracker-thread").start(() -> {
                Threads.IS_TRACKER_THREAD.set(true);
                try {
                    this.newTrackerTick();
                }
                catch (final Exception ex) {}
                finally {
                    Threads.IS_TRACKER_THREAD.remove();
                }
            });
            return;
        }
        this.newTrackerTick();
    }
    
    public void sendToTrackingPlayers(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        final TrackedEntity trackedEntity = this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.sendToTrackingPlayers(packet);
        }
    }
    
    public void sendToTrackingPlayersFiltered(final Entity entity, final Packet<? super ClientGamePacketListener> packet, final Predicate<ServerPlayer> filter) {
        final TrackedEntity trackedEntity = this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.sendToTrackingPlayersFiltered(packet, filter);
        }
    }
    
    protected void sendToTrackingPlayersAndSelf(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        final TrackedEntity trackedEntity = this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.sendToTrackingPlayersAndSelf(packet);
        }
    }
    
    public boolean isTrackedByAnyPlayer(final Entity entity) {
        final TrackedEntity trackedEntity = this.entityMap.get(entity.getId());
        return trackedEntity != null && !trackedEntity.seenBy.isEmpty();
    }
    
    public void forEachEntityTrackedBy(final ServerPlayer player, final Consumer<Entity> action) {
        for (final TrackedEntity trackedEntity : this.entityMap.values()) {
            if (trackedEntity.seenBy.contains(player.connection)) {
                action.accept(trackedEntity.entity);
            }
        }
    }
    
    public void resendBiomesForChunks(final List<ChunkAccess> chunks) {
        final Map<ServerPlayer, List<LevelChunk>> map = new HashMap<ServerPlayer, List<LevelChunk>>();
        for (final ChunkAccess chunkAccess : chunks) {
            final ChunkPos pos = chunkAccess.getPos();
            LevelChunk levelChunk2;
            if (chunkAccess instanceof final LevelChunk levelChunk3) {
                final LevelChunk levelChunk = levelChunk2 = levelChunk3;
            }
            else {
                levelChunk2 = this.level.getChunk(pos.x, pos.z);
            }
            for (final ServerPlayer serverPlayer : this.getPlayers(pos, false)) {
                map.computeIfAbsent(serverPlayer, serverPlayer1 -> new ArrayList()).add(levelChunk2);
            }
        }
        map.forEach((serverPlayer1, list) -> serverPlayer1.connection.send(ClientboundChunksBiomesPacket.forChunks(list)));
    }
    
    protected PoiManager getPoiManager() {
        return this.poiManager;
    }
    
    public String getStorageName() {
        return this.storageName;
    }
    
    void onFullChunkStatusChange(final ChunkPos chunkPos, final FullChunkStatus fullChunkStatus) {
        this.chunkStatusListener.onChunkStatusChange(chunkPos, fullChunkStatus);
    }
    
    public void waitForLightBeforeSending(final ChunkPos chunkPos, final int range) {
    }
    
    public void forEachReadyToSendChunk(final Consumer<LevelChunk> action) {
        for (final ChunkHolder chunkHolder : this.level.moonrise$getChunkTaskScheduler().chunkHolderManager.getOldChunkHolders()) {
            final LevelChunk chunkToSend = chunkHolder.getChunkToSend();
            if (chunkToSend != null) {
                action.accept(chunkToSend);
            }
        }
    }
    
    public int addStaticFakeEntity(final BiFunction<Integer, Set<ServerPlayerConnection>, AbstractServerEntity> entityFactory, final int range, final double x, final double z) {
        final int entityId = Entity.nextEntityId();
        final Set<ServerPlayerConnection> seenBy = (Set<ServerPlayerConnection>)(UniverseConfig.enableAsynchronousTracker ? new CopyOnWriteArraySet<Object>() : new ReferenceOpenHashSet<Object>());
        this.addFakeEntity(entityId, new StaticFakeTrackedEntity(entityFactory.apply(entityId, seenBy), seenBy, range, entityId, x, z));
        return entityId;
    }
    
    public int addMovingFakeEntity(final BiFunction<Integer, Set<ServerPlayerConnection>, AbstractServerEntity> entityFactory, final int range, final Location location) {
        final int entityId = Entity.nextEntityId();
        final Set<ServerPlayerConnection> seenBy = (Set<ServerPlayerConnection>)(UniverseConfig.enableAsynchronousTracker ? new CopyOnWriteArraySet<Object>() : new ReferenceOpenHashSet<Object>());
        this.addFakeEntity(entityId, new MovingFakeTrackedEntity(entityFactory.apply(entityId, seenBy), seenBy, range, entityId, location));
        return entityId;
    }
    
    public void addFakeEntity(final int entityId, final AbstractFakeTrackedEntity tracker) {
        this.fakeEntityMap.put(entityId, tracker);
        tracker.updatePlayers(this.level.players());
    }
    
    public void removeFakeEntity(final int entityId) {
        final AbstractFakeTrackedEntity entity = this.fakeEntityMap.remove(entityId);
        if (entity != null) {
            entity.broadcastRemoved();
        }
    }
    
    static {
        UNLOADED_CHUNK_LIST_RESULT = ChunkResult.error("Unloaded chunks found in range");
        UNLOADED_CHUNK_LIST_FUTURE = CompletableFuture.completedFuture(ChunkMap.UNLOADED_CHUNK_LIST_RESULT);
        LOGGER = LogUtils.getLogger();
        FORCED_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
    }
    
    public static final class CallbackExecutor implements Executor, Runnable
    {
        private final Queue<Runnable> queue;
        
        public CallbackExecutor() {
            this.queue = new ArrayDeque<Runnable>();
        }
        
        @Override
        public void execute(final Runnable runnable) {
            this.queue.add(runnable);
        }
        
        @Override
        public void run() {
            Runnable task;
            while ((task = this.queue.poll()) != null) {
                task.run();
            }
        }
    }
    
    public class DistanceManager extends net.minecraft.server.level.DistanceManager implements ChunkSystemDistanceManager
    {
        protected DistanceManager(final TicketStorage ticketStorage, final Executor dispatcher, final Executor mainThreadExecutor) {
            super(ticketStorage, dispatcher, mainThreadExecutor);
        }
        
        @Override
        public final ChunkMap moonrise$getChunkMap() {
            return ChunkMap.this;
        }
        
        @Override
        protected boolean isChunkToRemove(final long chunkPos) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected ChunkHolder getChunk(final long chunkPos) {
            return ChunkMap.this.getUpdatingChunkIfPresent(chunkPos);
        }
        
        @Override
        protected ChunkHolder updateChunkScheduling(final long chunkPos, final int newLevel, final ChunkHolder holder, final int oldLevel) {
            return ChunkMap.this.updateChunkScheduling(chunkPos, newLevel, holder, oldLevel);
        }
    }
    
    public class TrackedEntity implements ServerEntity.Synchronizer, EntityTrackerTrackedEntity
    {
        public final ServerEntity serverEntity;
        final Entity entity;
        private final int range;
        SectionPos lastSectionPos;
        public final Set<ServerPlayerConnection> seenBy;
        private long lastChunkUpdate;
        private NearbyPlayers.TrackedChunk lastTrackedChunk;
        private AbstractInjectedServerEntity[] injectedEntities;
        
        public int addInjectedEntity(final AbstractInjectedServerEntity injectedEntity) {
            this.injectedEntities = Arrays.copyOf(this.injectedEntities, this.injectedEntities.length + 1);
            int index;
            for (index = 0; index < this.injectedEntities.length - 1 && this.injectedEntities[index].getPriority() >= injectedEntity.getPriority(); ++index) {}
            for (int i = this.injectedEntities.length - 1; i > index; --i) {
                (this.injectedEntities[i] = this.injectedEntities[i - 1]).updateIndex(i);
            }
            (this.injectedEntities[index] = injectedEntity).updateIndex(index);
            for (final ServerPlayerConnection viewer : this.seenBy) {
                injectedEntity.addPairing(viewer.getPlayer());
            }
            return index;
        }
        
        public AbstractInjectedServerEntity removeInjectedEntity(final int index) {
            final AbstractInjectedServerEntity removed = this.injectedEntities[index];
            for (int i = index; i < this.injectedEntities.length - 1; ++i) {
                (this.injectedEntities[i] = this.injectedEntities[i + 1]).updateIndex(i);
            }
            this.injectedEntities = Arrays.copyOf(this.injectedEntities, this.injectedEntities.length - 1);
            for (final ServerPlayerConnection viewer : this.seenBy) {
                removed.removePairing(viewer.getPlayer());
            }
            return removed;
        }
        
        public void tickInjectedEntities() {
            for (final AbstractInjectedServerEntity injectedEntity : this.injectedEntities) {
                injectedEntity.sendChanges();
            }
        }
        
        @Override
        public final void moonrise$tick(final NearbyPlayers.TrackedChunk chunk) {
            if (chunk == null) {
                this.moonrise$clearPlayers();
                return;
            }
            final ReferenceList<ServerPlayer> players = chunk.getPlayers(NearbyPlayers.NearbyMapType.VIEW_DISTANCE);
            if (players == null) {
                this.moonrise$clearPlayers();
                return;
            }
            final long lastChunkUpdate = this.lastChunkUpdate;
            final long currChunkUpdate = chunk.getUpdateCount();
            final NearbyPlayers.TrackedChunk lastTrackedChunk = this.lastTrackedChunk;
            this.lastChunkUpdate = currChunkUpdate;
            this.lastTrackedChunk = chunk;
            final ServerPlayer[] playersRaw = players.getRawDataUnchecked();
            for (int i = 0, len = players.size(); i < len; ++i) {
                final ServerPlayer player = playersRaw[i];
                this.updatePlayer(player);
            }
            if (lastChunkUpdate != currChunkUpdate || lastTrackedChunk != chunk) {
                for (final ServerPlayerConnection conn : new ArrayList(this.seenBy)) {
                    final ServerPlayer player = conn.getPlayer();
                    if (!players.contains(player)) {
                        this.removePlayer(player);
                    }
                }
            }
        }
        
        @Override
        public final void moonrise$removeNonTickThreadPlayers() {
            boolean foundToRemove = false;
            for (final ServerPlayerConnection conn : this.seenBy) {
                if (!TickThread.isTickThreadFor(conn.getPlayer())) {
                    foundToRemove = true;
                    break;
                }
            }
            if (!foundToRemove) {
                return;
            }
            for (final ServerPlayerConnection conn : new ArrayList(this.seenBy)) {
                final ServerPlayer player = conn.getPlayer();
                if (!TickThread.isTickThreadFor(player)) {
                    this.removePlayer(player);
                }
            }
        }
        
        @Override
        public final void moonrise$clearPlayers() {
            this.lastChunkUpdate = -1L;
            this.lastTrackedChunk = null;
            if (this.seenBy.isEmpty()) {
                return;
            }
            for (final ServerPlayerConnection conn : new ArrayList(this.seenBy)) {
                final ServerPlayer player = conn.getPlayer();
                this.removePlayer(player);
            }
        }
        
        @Override
        public final boolean moonrise$hasPlayers() {
            return !this.seenBy.isEmpty();
        }
        
        public TrackedEntity(final Entity entity, final int range, final int updateInterval, final boolean trackDelta) {
            this.seenBy = (Set<ServerPlayerConnection>)(UniverseConfig.enableAsynchronousTracker ? new CopyOnWriteArraySet<Object>() : new ReferenceOpenHashSet<Object>());
            this.lastChunkUpdate = -1L;
            this.injectedEntities = new AbstractInjectedServerEntity[0];
            this.serverEntity = new ServerEntity(ChunkMap.this.level, entity, updateInterval, trackDelta, this, this.seenBy);
            this.entity = entity;
            this.range = range;
            this.lastSectionPos = SectionPos.of(entity);
        }
        
        @Override
        public boolean equals(final Object other) {
            return other instanceof TrackedEntity && ((TrackedEntity)other).entity.getId() == this.entity.getId();
        }
        
        @Override
        public int hashCode() {
            return this.entity.getId();
        }
        
        @Override
        public void sendToTrackingPlayers(final Packet<? super ClientGamePacketListener> packet) {
            for (final ServerPlayerConnection serverPlayerConnection : this.seenBy) {
                serverPlayerConnection.send(packet);
            }
        }
        
        @Override
        public void sendToTrackingPlayersAndSelf(final Packet<? super ClientGamePacketListener> packet) {
            this.sendToTrackingPlayers(packet);
            final Entity entity = this.entity;
            if (entity instanceof final ServerPlayer serverPlayer) {
                serverPlayer.connection.send(packet);
            }
        }
        
        @Override
        public void sendToTrackingPlayersFiltered(final Packet<? super ClientGamePacketListener> packet, final Predicate<ServerPlayer> filter) {
            for (final ServerPlayerConnection serverPlayerConnection : this.seenBy) {
                if (filter.test(serverPlayerConnection.getPlayer())) {
                    serverPlayerConnection.send(packet);
                }
            }
        }
        
        public void broadcastRemoved() {
            for (final ServerPlayerConnection serverPlayerConnection : this.seenBy) {
                if (serverPlayerConnection != null) {
                    final ServerPlayer player = serverPlayerConnection.getPlayer();
                    this.serverEntity.removePairing(player);
                    for (final AbstractInjectedServerEntity injectedEntity : this.injectedEntities) {
                        injectedEntity.removePairing(player);
                    }
                }
            }
        }
        
        public void removePlayer(final ServerPlayer player) {
            AsyncCatcher.catchOp("player tracker clear");
            if (this.seenBy.remove(player.connection)) {
                this.serverEntity.removePairing(player);
                for (final AbstractInjectedServerEntity injectedEntity : this.injectedEntities) {
                    injectedEntity.removePairing(player);
                }
                if (this.seenBy.isEmpty()) {
                    ChunkMap.this.level.debugSynchronizers().dropEntity(this.entity);
                }
            }
        }
        
        public void updatePlayer(final ServerPlayer player) {
            AsyncCatcher.catchOp("player tracker update");
            if (player != this.entity) {
                final double vec3_dx = player.getX() - this.entity.getX();
                final double vec3_dz = player.getZ() - this.entity.getZ();
                final int playerViewDistance = ChunkMap.this.getPlayerViewDistance(player);
                final double d = Math.min(this.getEffectiveRange(), playerViewDistance * 16);
                final double d2 = vec3_dx * vec3_dx + vec3_dz * vec3_dz;
                final double d3 = d * d;
                boolean flag = d2 <= d3;
                if (flag && ChunkMap.this.level.paperConfig().entities.trackingRangeY.enabled) {
                    final double rangeY = ChunkMap.this.level.paperConfig().entities.trackingRangeY.get(this.entity, -1);
                    if (rangeY != -1.0) {
                        final double vec3_dy = player.getY() - this.entity.getY();
                        flag = (vec3_dy * vec3_dy <= rangeY * rangeY);
                    }
                }
                flag = (flag && this.entity.broadcastToPlayer(player) && ChunkMap.this.isChunkTracked(player, this.entity.chunkPosition().x, this.entity.chunkPosition().z));
                if (flag && !player.getBukkitEntity().canSeeTrackerPlayer(this.entity.getBukkitEntity())) {
                    flag = false;
                }
                if (flag && !player.canTrack(this.entity)) {
                    flag = false;
                }
                if (flag) {
                    if (this.seenBy.add(player.connection)) {
                        for (final AbstractInjectedServerEntity injectedEntity : this.injectedEntities) {
                            if (!injectedEntity.addPairing(player)) {
                                this.seenBy.remove(player.connection);
                                return;
                            }
                        }
                        if (PlayerTrackEntityEvent.getHandlerList().getRegisteredListeners().length == 0 || new PlayerTrackEntityEvent(player.getBukkitEntity(), this.entity.getBukkitEntity()).callEvent()) {
                            this.serverEntity.addPairing(player);
                            if (this.seenBy.size() == 1) {
                                ChunkMap.this.level.debugSynchronizers().registerEntity(this.entity);
                            }
                            ChunkMap.this.level.debugSynchronizers().startTrackingEntity(player, this.entity);
                        }
                        this.serverEntity.onPlayerAdd();
                    }
                }
                else {
                    for (final AbstractInjectedServerEntity injectedEntity : this.injectedEntities) {
                        if (!injectedEntity.removePairing(player)) {
                            this.seenBy.add(player.connection);
                            return;
                        }
                    }
                    this.removePlayer(player);
                }
            }
        }
        
        private int scaledRange(final int trackingDistance) {
            return ChunkMap.this.level.getServer().getScaledTrackingDistance(trackingDistance);
        }
        
        private int getEffectiveRange() {
            if (UniverseConfig.useInitialEntityTrackingRange) {
                return TrackingRange.getEntityTrackingRange(this.entity, this.entity.getType().clientTrackingRange() * 16);
            }
            final Entity entity = this.entity;
            int range = this.range;
            if (entity.getPassengers() == ImmutableList.of()) {
                return this.scaledRange(range);
            }
            final List<Entity> passengers = (List)entity.getIndirectPassengers();
            for (int i = 0, len = passengers.size(); i < len; ++i) {
                final Entity passenger = passengers.get(i);
                range = Math.max(range, PlatformHooks.get().modifyEntityTrackingRange(passenger, passenger.getType().clientTrackingRange() << 4));
            }
            return this.scaledRange(range);
        }
        
        public void updatePlayers(final List<ServerPlayer> playersList) {
            for (final ServerPlayer serverPlayer : playersList) {
                this.updatePlayer(serverPlayer);
            }
        }
    }
}
