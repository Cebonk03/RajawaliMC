// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.block.state.StateHolder;
import org.bukkit.plugin.PluginManager;
import org.bukkit.craftbukkit.entity.CraftEntity;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.level.saveddata.SavedData;
import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.waypoints.WaypointTransmitter;
import java.util.concurrent.TimeUnit;
import com.mojang.logging.LogUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.CrashReportCategory;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.Difficulty;
import org.spigotmc.AsyncCatcher;
import net.minecraft.world.level.entity.LevelEntityGetter;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Comparator;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.CsvOutput;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.level.NaturalSpawner;
import java.io.Writer;
import net.minecraft.ReportType;
import net.minecraft.CrashReport;
import net.minecraft.world.entity.MobCategory;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.bukkit.Location;
import org.bukkit.event.world.SpawnChangeEvent;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.saveddata.maps.MapIndex;
import org.bukkit.map.MapView;
import org.bukkit.event.server.MapInitializeEvent;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.item.crafting.RecipeManager;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.tags.TagKey;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import java.util.Collection;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ConcurrentModificationException;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.Util;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import io.papermc.paper.event.block.BlockBreakProgressUpdateEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.stream.Stream;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.util.AbortableIterationConsumer;
import java.util.function.Predicate;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.storage.DimensionDataStorage;
import java.io.IOException;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.core.HolderLookup;
import org.bukkit.event.world.WorldSaveEvent;
import org.bukkit.Bukkit;
import net.minecraft.world.level.material.FluidState;
import org.bukkit.WeatherType;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.core.SectionPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import java.util.Optional;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SnowLayerBlock;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.event.weather.LightningStrikeEvent;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LightningBolt;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.chunk.PalettedContainer;
import ca.spottedleaf.moonrise.common.list.ShortList;
import ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.TickRateManager;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import com.universeprojects.util.thread.Threads;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.Event;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.exception.ServerInternalException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import io.papermc.paper.entity.activation.ActivationRange;
import org.bukkit.event.world.TimeSkipEvent;
import java.util.function.BooleanSupplier;
import net.minecraft.core.Holder;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFixer;
import net.minecraft.world.level.biome.BiomeSource;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.Executors;
import com.universeprojects.util.thread.world.factory.WorldThreadFactory;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelCallback;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup;
import com.universeprojects.util.NOOPServerWaypointManager;
import java.util.Objects;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import com.universeprojects.util.secureseed.Globals;
import org.bukkit.craftbukkit.generator.CustomChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.craftbukkit.generator.CustomWorldChunkManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import org.bukkit.craftbukkit.util.WorldUUID;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import com.google.common.collect.Lists;
import io.papermc.paper.configuration.WorldConfiguration;
import org.spigotmc.SpigotWorldConfig;
import java.util.function.Function;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.core.RegistryAccess;
import io.papermc.paper.configuration.PaperConfigurations;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.World;
import java.util.concurrent.Executor;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.world.level.ChunkPos;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.util.Collections;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import io.papermc.paper.threadedregions.TickRegions;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.Consumer;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.level.border.WorldBorder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import ca.spottedleaf.moonrise.common.list.ReferenceList;
import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.common.misc.NearbyPlayers;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController;
import ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController;
import ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController;
import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import alternate.current.wire.WireHandler;
import net.minecraft.server.level.progress.LevelLoadListener;
import java.util.UUID;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.util.debug.LevelDebugSynchronizers;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.BlockEventData;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.entity.Mob;
import java.util.Set;
import net.minecraft.world.level.pathfinder.PathTypeCache;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.world.level.gamerules.GameRules;
import com.universeprojects.util.tick.TickTimes;
import java.util.concurrent.ExecutorService;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.server.MinecraftServer;
import java.util.List;
import org.slf4j.Logger;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.core.BlockPos;
import ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.Level;

public class ServerLevel extends Level implements ServerEntityGetter, WorldGenLevel, ChunkSystemServerLevel, ChunkSystemLevelReader, ChunkTickServerLevel
{
    public static final BlockPos END_SPAWN_POINT;
    public static final IntProvider RAIN_DELAY;
    public static final IntProvider RAIN_DURATION;
    private static final IntProvider THUNDER_DELAY;
    public static final IntProvider THUNDER_DURATION;
    private static final Logger LOGGER;
    private static final int EMPTY_TIME_NO_TICK = 300;
    private static final int MAX_SCHEDULED_TICKS_PER_TICK = 65536;
    final List<ServerPlayer> players;
    public final ServerChunkCache chunkSource;
    private final MinecraftServer server;
    public final PrimaryLevelData serverLevelData;
    final EntityTickList entityTickList;
    public ExecutorService tickExecutor;
    public final TickTimes tickTimes5s;
    public final TickTimes tickTimes10s;
    public final TickTimes tickTimes60s;
    public final GameRules cachedGameRules;
    private final ServerWaypointManager waypointManager;
    private final EnvironmentAttributeSystem environmentAttributes;
    private final GameEventDispatcher gameEventDispatcher;
    public boolean noSave;
    private final SleepStatus sleepStatus;
    private int emptyTime;
    private final PortalForcer portalForcer;
    private final LevelTicks<Block> blockTicks;
    private final LevelTicks<Fluid> fluidTicks;
    private final PathTypeCache pathTypesByPosCache;
    final Set<Mob> navigatingMobs;
    volatile boolean isUpdatingNavigations;
    protected final Raids raids;
    private final ObjectLinkedOpenHashSet<BlockEventData> blockEvents;
    private final List<BlockEventData> blockEventsToReschedule;
    private boolean handlingTick;
    private final List<CustomSpawner> customSpawners;
    private EndDragonFight dragonFight;
    final Int2ObjectMap<EnderDragonPart> dragonParts;
    private final StructureManager structureManager;
    private final StructureCheck structureCheck;
    private final boolean tickTime;
    private final RandomSequences randomSequences;
    final LevelDebugSynchronizers debugSynchronizers;
    public final LevelStorageSource.LevelStorageAccess levelStorageAccess;
    public final UUID uuid;
    public final LevelLoadListener levelLoadListener;
    public boolean hasPhysicsEvent;
    public boolean hasEntityMoveEvent;
    private final WireHandler wireHandler;
    private final RegionizedPlayerChunkLoader.ViewDistanceHolder viewDistanceHolder;
    private final RegionizedPlayerChunkLoader chunkLoader;
    private final EntityDataController entityDataController;
    private final PoiDataController poiDataController;
    private final ChunkDataController chunkDataController;
    private final ChunkTaskScheduler chunkTaskScheduler;
    private long lastMidTickFailure;
    private long tickedBlocksOrFluids;
    private final NearbyPlayers nearbyPlayers;
    private static final LevelChunk[] EMPTY_LEVEL_CHUNKS;
    private final ReferenceList<LevelChunk> loadedChunks;
    private final ReferenceList<LevelChunk> tickingChunks;
    private final ReferenceList<LevelChunk> entityTickingChunks;
    private final ReferenceList<LevelChunk> playerTickingChunks;
    private final Long2IntOpenHashMap playerTickingRequests;
    private int currentIceAndSnowTick;
    public WorldBorder cachedWorldBorder;
    public boolean isLocatorBarEnabled;
    private long lagCompensationTick;
    private static final long LAG_COMPENSATION_TICK_INTERVAL;
    private final GlobalTemptationLookup globalTemptationLookup;
    
    @Override
    public LevelChunk getChunkIfLoaded(final int x, final int z) {
        return this.chunkSource.getChunkAtIfLoadedImmediately(x, z);
    }
    
    @Override
    public ResourceKey<LevelStem> getTypeKey() {
        return this.levelStorageAccess.dimensionType;
    }
    
    public final boolean areChunksLoadedForMove(final AABB box) {
        final int minBlockX = Mth.floor(box.minX - 1.0E-7) - 3;
        final int maxBlockX = Mth.floor(box.maxX + 1.0E-7) + 3;
        final int minBlockZ = Mth.floor(box.minZ - 1.0E-7) - 3;
        final int maxBlockZ = Mth.floor(box.maxZ + 1.0E-7) + 3;
        final int minChunkX = minBlockX >> 4;
        final int maxChunkX = maxBlockX >> 4;
        final int minChunkZ = minBlockZ >> 4;
        final int maxChunkZ = maxBlockZ >> 4;
        final ServerChunkCache chunkProvider = this.getChunkSource();
        for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
            for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                if (chunkProvider.getChunkAtIfLoadedImmediately(cx, cz) == null) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public final void loadChunksForMoveAsync(final AABB box, final Priority priority, final Consumer<List<ChunkAccess>> onLoad) {
        final int minBlockX = Mth.floor(box.minX - 1.0E-7) - 3;
        final int minBlockZ = Mth.floor(box.minZ - 1.0E-7) - 3;
        final int maxBlockX = Mth.floor(box.maxX + 1.0E-7) + 3;
        final int maxBlockZ = Mth.floor(box.maxZ + 1.0E-7) + 3;
        final int minChunkX = minBlockX >> 4;
        final int minChunkZ = minBlockZ >> 4;
        final int maxChunkX = maxBlockX >> 4;
        final int maxChunkZ = maxBlockZ >> 4;
        this.loadChunks(minChunkX, minChunkZ, maxChunkX, maxChunkZ, priority, onLoad);
    }
    
    public final void loadChunks(final int minChunkX, final int minChunkZ, final int maxChunkX, final int maxChunkZ, final Priority priority, final Consumer<List<ChunkAccess>> onLoad) {
        this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, priority, onLoad);
    }
    
    @Override
    public Player getPlayerByUUID(final UUID uuid) {
        final Player player = this.getServer().getPlayerList().getPlayer(uuid);
        return (player != null && player.level() == this) ? player : null;
    }
    
    @Override
    public final LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
        return this.chunkSource.getChunkNow(chunkX, chunkZ);
    }
    
    @Override
    public final ChunkAccess moonrise$getAnyChunkIfLoaded(final int chunkX, final int chunkZ) {
        final NewChunkHolder newChunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        if (newChunkHolder == null) {
            return null;
        }
        final NewChunkHolder.ChunkCompletion lastCompletion = newChunkHolder.getLastChunkCompletion();
        return (lastCompletion == null) ? null : lastCompletion.chunk();
    }
    
    @Override
    public final ChunkAccess moonrise$getSpecificChunkIfLoaded(final int chunkX, final int chunkZ, final ChunkStatus leastStatus) {
        final NewChunkHolder newChunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        if (newChunkHolder == null) {
            return null;
        }
        return newChunkHolder.getChunkIfPresentUnchecked(leastStatus);
    }
    
    @Override
    public final void moonrise$midTickTasks() {
        this.server.moonrise$executeMidTickTasks();
    }
    
    @Override
    public final ChunkAccess moonrise$syncLoadNonFull(final int chunkX, final int chunkZ, final ChunkStatus status) {
        return this.moonrise$getChunkTaskScheduler().syncLoadNonFull(chunkX, chunkZ, status);
    }
    
    @Override
    public final ChunkTaskScheduler moonrise$getChunkTaskScheduler() {
        return this.chunkTaskScheduler;
    }
    
    @Override
    public final MoonriseRegionFileIO.RegionDataController moonrise$getChunkDataController() {
        return this.chunkDataController;
    }
    
    @Override
    public final MoonriseRegionFileIO.RegionDataController moonrise$getPoiChunkDataController() {
        return this.poiDataController;
    }
    
    @Override
    public final MoonriseRegionFileIO.RegionDataController moonrise$getEntityChunkDataController() {
        return this.entityDataController;
    }
    
    @Override
    public final int moonrise$getRegionChunkShift() {
        return TickRegions.getRegionChunkShift();
    }
    
    @Override
    public final RegionizedPlayerChunkLoader moonrise$getPlayerChunkLoader() {
        return this.chunkLoader;
    }
    
    @Override
    public final void moonrise$loadChunksAsync(final BlockPos pos, final int radiusBlocks, final Priority priority, final Consumer<List<ChunkAccess>> onLoad) {
        this.moonrise$loadChunksAsync(pos.getX() - radiusBlocks >> 4, pos.getX() + radiusBlocks >> 4, pos.getZ() - radiusBlocks >> 4, pos.getZ() + radiusBlocks >> 4, priority, onLoad);
    }
    
    @Override
    public final void moonrise$loadChunksAsync(final BlockPos pos, final int radiusBlocks, final ChunkStatus chunkStatus, final Priority priority, final Consumer<List<ChunkAccess>> onLoad) {
        this.moonrise$loadChunksAsync(pos.getX() - radiusBlocks >> 4, pos.getX() + radiusBlocks >> 4, pos.getZ() - radiusBlocks >> 4, pos.getZ() + radiusBlocks >> 4, chunkStatus, priority, onLoad);
    }
    
    @Override
    public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ, final Priority priority, final Consumer<List<ChunkAccess>> onLoad) {
        this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, ChunkStatus.FULL, priority, onLoad);
    }
    
    @Override
    public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ, final ChunkStatus chunkStatus, final Priority priority, final Consumer<List<ChunkAccess>> onLoad) {
        this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, chunkStatus, priority, onLoad, null);
    }
    
    @Override
    public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ, final ChunkStatus chunkStatus, final Priority priority, final Consumer<List<ChunkAccess>> onLoad, final Consumer<ChunkAccess> onEachLoad) {
        final ChunkTaskScheduler chunkTaskScheduler = this.moonrise$getChunkTaskScheduler();
        final ChunkHolderManager chunkHolderManager = chunkTaskScheduler.chunkHolderManager;
        final int requiredChunks = (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
        final AtomicInteger loadedChunks = new AtomicInteger();
        final Long holderIdentifier = ChunkTaskScheduler.getNextChunkLoadId();
        final int ticketLevel = ChunkTaskScheduler.getTicketLevel(chunkStatus);
        final List<ChunkAccess> ret = new ArrayList<ChunkAccess>(requiredChunks);
        final Consumer<ChunkAccess> consumer = chunk -> {
            if (chunk != null) {
                synchronized (ret) {
                    ret.add(chunk);
                }
                chunkHolderManager.addTicketAtLevel(ChunkTaskScheduler.CHUNK_LOAD, chunk.getPos(), ticketLevel, holderIdentifier);
            }
            if (onEachLoad != null) {
                onEachLoad.accept(chunk);
            }
            if (loadedChunks.incrementAndGet() == requiredChunks) {
                try {
                    if (onLoad != null) {
                        onLoad.accept(Collections.unmodifiableList((List<?>)ret));
                    }
                }
                finally {
                    for (int i = 0, len = ret.size(); i < len; ++i) {
                        final ChunkPos chunkPos = ret.get(i).getPos();
                        chunkHolderManager.removeTicketAtLevel(ChunkTaskScheduler.CHUNK_LOAD, chunkPos, ticketLevel, holderIdentifier);
                    }
                }
            }
            return;
        };
        for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
            for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                PlatformHooks.get().scheduleChunkLoad(this, cx, cz, ChunkStatus.FULL, true, priority, consumer);
            }
        }
    }
    
    @Override
    public final RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder() {
        return this.viewDistanceHolder;
    }
    
    @Override
    public final long moonrise$getLastMidTickFailure() {
        return this.lastMidTickFailure;
    }
    
    @Override
    public final void moonrise$setLastMidTickFailure(final long time) {
        this.lastMidTickFailure = time;
    }
    
    @Override
    public final NearbyPlayers moonrise$getNearbyPlayers() {
        return this.nearbyPlayers;
    }
    
    @Override
    public final ReferenceList<LevelChunk> moonrise$getLoadedChunks() {
        return this.loadedChunks;
    }
    
    @Override
    public final ReferenceList<LevelChunk> moonrise$getTickingChunks() {
        return this.tickingChunks;
    }
    
    @Override
    public final ReferenceList<LevelChunk> moonrise$getEntityTickingChunks() {
        return this.entityTickingChunks;
    }
    
    @Override
    public final boolean moonrise$areChunksLoaded(final int fromX, final int fromZ, final int toX, final int toZ) {
        final ServerChunkCache chunkSource = this.chunkSource;
        for (int currZ = fromZ; currZ <= toZ; ++currZ) {
            for (int currX = fromX; currX <= toX; ++currX) {
                if (!chunkSource.hasChunk(currX, currZ)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    @Override
    public final void moonrise$issueEmergencySave() {
        this.moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(true, true, true, true);
    }
    
    @Override
    public final ReferenceList<LevelChunk> moonrise$getPlayerTickingChunks() {
        return this.playerTickingChunks;
    }
    
    @Override
    public final void moonrise$markChunkForPlayerTicking(final LevelChunk chunk) {
        if (!this.playerTickingRequests.containsKey(chunk.coordinateKey)) {
            return;
        }
        this.playerTickingChunks.add(chunk);
    }
    
    @Override
    public final void moonrise$removeChunkForPlayerTicking(final LevelChunk chunk) {
        this.playerTickingChunks.remove(chunk);
    }
    
    @Override
    public final void moonrise$addPlayerTickingRequest(final int chunkX, final int chunkZ) {
        TickThread.ensureTickThread(this, chunkX, chunkZ, "Cannot add ticking request async");
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        if (this.playerTickingRequests.addTo(chunkKey, 1) != 0) {
            return;
        }
        final NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkKey);
        if (chunkHolder == null || !chunkHolder.isTickingReady()) {
            return;
        }
        this.playerTickingChunks.add((LevelChunk)chunkHolder.getCurrentChunk());
    }
    
    @Override
    public final void moonrise$removePlayerTickingRequest(final int chunkX, final int chunkZ) {
        TickThread.ensureTickThread(this, chunkX, chunkZ, "Cannot remove ticking request async");
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        final int val = this.playerTickingRequests.addTo(chunkKey, -1);
        if (val <= 0) {
            throw new IllegalStateException("Negative counter");
        }
        if (val != 1) {
            return;
        }
        final NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkKey);
        if (chunkHolder == null || !chunkHolder.isTickingReady()) {
            return;
        }
        this.playerTickingChunks.remove((LevelChunk)chunkHolder.getCurrentChunk());
    }
    
    public ServerLevel(final MinecraftServer server, final Executor dispatcher, final LevelStorageSource.LevelStorageAccess levelStorageAccess, final PrimaryLevelData serverLevelData, final ResourceKey<Level> dimension, final LevelStem levelStem, final boolean isDebug, final long biomeZoomSeed, final List<CustomSpawner> customSpawners, final boolean tickTime, final RandomSequences randomSequences, final World.Environment env, final ChunkGenerator gen, final BiomeProvider biomeProvider) {
        super(serverLevelData, dimension, server.registryAccess(), levelStem.type(), false, isDebug, biomeZoomSeed, server.getMaxChainedNeighborUpdates(), gen, biomeProvider, env, (Function<SpigotWorldConfig, WorldConfiguration>)(UniverseConfig.cacheWorldConfigurations ? null : (spigotConfig -> server.paperConfigurations.createWorldConfig(PaperConfigurations.createWorldContextMap(levelStorageAccess.levelDirectory.path(), serverLevelData.getLevelName(), dimension.identifier(), spigotConfig, server.registryAccess(), serverLevelData.getGameRules())))), UniverseConfig.cacheWorldConfigurations ? server.worldConfigs.get(levelStorageAccess.levelDirectory.path(), serverLevelData.getLevelName(), dimension.identifier(), server.registryAccess(), serverLevelData.getGameRules(), server.paperConfigurations) : null, dispatcher);
        this.players = (List<ServerPlayer>)Lists.newArrayList();
        this.entityTickList = new EntityTickList(this);
        this.tickTimes5s = new TickTimes(100);
        this.tickTimes10s = new TickTimes(200);
        this.tickTimes60s = new TickTimes(1200);
        this.blockTicks = new LevelTicks<Block>(this::isPositionTickingWithEntitiesLoaded);
        this.fluidTicks = new LevelTicks<Fluid>(this::isPositionTickingWithEntitiesLoaded);
        this.pathTypesByPosCache = new PathTypeCache();
        this.navigatingMobs = new ObjectOpenHashSet<Mob>();
        this.blockEvents = new ObjectLinkedOpenHashSet<BlockEventData>();
        this.blockEventsToReschedule = new ArrayList<BlockEventData>(64);
        this.dragonParts = new Int2ObjectOpenHashMap<EnderDragonPart>();
        this.debugSynchronizers = new LevelDebugSynchronizers(this);
        this.hasPhysicsEvent = true;
        this.wireHandler = new WireHandler(this);
        this.viewDistanceHolder = new RegionizedPlayerChunkLoader.ViewDistanceHolder();
        this.chunkLoader = new RegionizedPlayerChunkLoader(this);
        this.nearbyPlayers = new NearbyPlayers(this);
        this.loadedChunks = new ReferenceList<LevelChunk>(ServerLevel.EMPTY_LEVEL_CHUNKS);
        this.tickingChunks = new ReferenceList<LevelChunk>(ServerLevel.EMPTY_LEVEL_CHUNKS);
        this.entityTickingChunks = new ReferenceList<LevelChunk>(ServerLevel.EMPTY_LEVEL_CHUNKS);
        this.playerTickingChunks = new ReferenceList<LevelChunk>(ServerLevel.EMPTY_LEVEL_CHUNKS);
        this.playerTickingRequests = new Long2IntOpenHashMap();
        this.currentIceAndSnowTick = 0;
        this.cachedWorldBorder = null;
        this.isLocatorBarEnabled = true;
        this.lagCompensationTick = MinecraftServer.SERVER_INIT;
        this.globalTemptationLookup = new GlobalTemptationLookup();
        this.levelStorageAccess = levelStorageAccess;
        this.uuid = WorldUUID.getOrCreate(levelStorageAccess.levelDirectory.path().toFile());
        this.levelLoadListener = new LoggingLevelLoadListener(false, this);
        this.tickTime = tickTime;
        this.server = server;
        this.customSpawners = customSpawners;
        this.serverLevelData = serverLevelData;
        net.minecraft.world.level.chunk.ChunkGenerator chunkGenerator = levelStem.generator();
        this.serverLevelData.setWorld(this);
        if (biomeProvider != null) {
            final BiomeSource biomeSource = new CustomWorldChunkManager(this.getWorld(), biomeProvider, this.server.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME), chunkGenerator.getBiomeSource());
            if (chunkGenerator instanceof final NoiseBasedChunkGenerator noiseBased) {
                chunkGenerator = new NoiseBasedChunkGenerator(biomeSource, noiseBased.settings);
            }
            else if (chunkGenerator instanceof final FlatLevelSource flatLevel) {
                chunkGenerator = new FlatLevelSource(flatLevel.settings(), biomeSource);
            }
        }
        if (gen != null) {
            chunkGenerator = new CustomChunkGenerator(this, chunkGenerator, gen);
        }
        Globals.init(this);
        final boolean flag = server.forceSynchronousWrites();
        final DataFixer fixerUpper = server.getFixerUpper();
        final int viewDistance = (this.serverLevelData.getViewDistance() > 0) ? this.serverLevelData.getViewDistance() : super.spigotConfig.viewDistance;
        final int simulationDistance = (this.serverLevelData.getSimulationDistance() > 0) ? this.serverLevelData.getSimulationDistance() : super.spigotConfig.simulationDistance;
        this.chunkSource = new ServerChunkCache(this, levelStorageAccess, fixerUpper, server.getStructureManager(), dispatcher, chunkGenerator, viewDistance, simulationDistance, flag, null, () -> server.overworld().getDataStorage());
        this.chunkSource.getGeneratorState().ensureStructuresGenerated();
        this.portalForcer = new PortalForcer(this);
        if (this.canHaveWeather()) {
            this.prepareWeather();
        }
        this.raids = this.getDataStorage().computeIfAbsent(Raids.getType(this.dimensionTypeRegistration()));
        if (!server.isSingleplayer()) {
            serverLevelData.setGameType(server.getDefaultGameType());
        }
        final long seed = server.getWorldData().worldGenOptions().seed();
        this.structureCheck = new StructureCheck(this.chunkSource.chunkScanner(), this.registryAccess(), server.getStructureManager(), this.getTypeKey(), chunkGenerator, this.chunkSource.randomState(), this, chunkGenerator.getBiomeSource(), seed, fixerUpper);
        this.structureManager = new StructureManager(this, this.serverLevelData.worldGenOptions(), this.structureCheck);
        if ((this.dimension() == Level.END && this.dimensionTypeRegistration().is(BuiltinDimensionTypes.END)) || env == World.Environment.THE_END) {
            this.dragonFight = new EndDragonFight(this, this.serverLevelData.worldGenOptions().seed(), this.serverLevelData.endDragonFightData());
        }
        else {
            this.dragonFight = null;
        }
        this.sleepStatus = new SleepStatus();
        this.gameEventDispatcher = new GameEventDispatcher(this);
        this.randomSequences = Objects.requireNonNullElseGet(randomSequences, () -> this.getDataStorage().computeIfAbsent(RandomSequences.TYPE));
        this.waypointManager = (UniverseConfig.disableLocatorBar ? new NOOPServerWaypointManager() : new ServerWaypointManager());
        this.environmentAttributes = EnvironmentAttributeSystem.builder().addDefaultLayers(this).build();
        this.cachedGameRules = serverLevelData.getGameRules();
        this.updateSkyBrightness();
        super.cachedLightEngine = this.chunkSource.lightEngine;
        this.moonrise$setEntityLookup(new ServerEntityLookup(this, new EntityCallbacks()));
        this.chunkTaskScheduler = new ChunkTaskScheduler(this);
        this.entityDataController = new EntityDataController(new EntityDataController.EntityRegionFileStorage(new RegionStorageInfo(levelStorageAccess.getLevelId(), dimension, "entities"), levelStorageAccess.getDimensionPath(dimension).resolve("entities"), server.forceSynchronousWrites()), this.chunkTaskScheduler);
        this.poiDataController = new PoiDataController(this, this.chunkTaskScheduler);
        this.chunkDataController = new ChunkDataController(this, this.chunkTaskScheduler);
        this.tickExecutor = Executors.newSingleThreadExecutor(new WorldThreadFactory(this.getWorld().getName()));
        this.getCraftServer().addWorld(this.getWorld());
    }
    
    @Override
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        return this.getChunkSource().getChunkAtIfLoadedImmediately(chunkX, chunkZ) != null;
    }
    
    @Deprecated
    @VisibleForTesting
    public void setDragonFight(final EndDragonFight dragonFight) {
        this.dragonFight = dragonFight;
    }
    
    public void setWeatherParameters(final int clearTime, final int weatherTime, final boolean isRaining, final boolean isThundering) {
        this.serverLevelData.setClearWeatherTime(clearTime);
        this.serverLevelData.setRainTime(weatherTime);
        this.serverLevelData.setThunderTime(weatherTime);
        this.serverLevelData.setRaining(isRaining, WeatherChangeEvent.Cause.COMMAND);
        this.serverLevelData.setThundering(isThundering, ThunderChangeEvent.Cause.COMMAND);
    }
    
    @Override
    public Holder<Biome> getUncachedNoiseBiome(final int x, final int y, final int z) {
        return this.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(x, y, z, this.getChunkSource().randomState().sampler());
    }
    
    public StructureManager structureManager() {
        return this.structureManager;
    }
    
    @Override
    public EnvironmentAttributeSystem environmentAttributes() {
        return this.environmentAttributes;
    }
    
    public void tick(final BooleanSupplier hasTimeLeft) {
        if (super.inUnloadState || super.isSpoofDimension) {
            return;
        }
        this.handlingTick = true;
        this.cachedGameRules.updateRules(this);
        final TickRateManager tickRateManager = this.tickRateManager();
        final boolean runsNormally = tickRateManager.runsNormally();
        if (runsNormally) {
            this.getWorldBorder().tick();
            if (!UniverseConfig.disableWeatherCycle) {
                this.advanceWeatherCycle();
            }
        }
        final int i = this.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE);
        if (this.sleepStatus.areEnoughSleeping(i) && this.sleepStatus.areEnoughDeepSleeping(i, this.players)) {
            final long newDayTime = super.levelData.getDayTime() + 24000L;
            final TimeSkipEvent event = new TimeSkipEvent(this.getWorld(), TimeSkipEvent.SkipReason.NIGHT_SKIP, newDayTime - newDayTime % 24000L - this.getDayTime());
            if (this.cachedGameRules.get(GameRules.ADVANCE_TIME) && event.callEvent()) {
                this.setDayTime(this.getDayTime() + event.getSkipAmount());
            }
            if (!event.isCancelled()) {
                this.wakeUpAllPlayers();
            }
            if (this.getGameRules().get(GameRules.ADVANCE_WEATHER) && this.isRaining()) {
                this.resetWeatherCycle();
            }
        }
        if (!UniverseConfig.disableSkyBrightnessUpdates) {
            this.updateSkyBrightness();
        }
        if (runsNormally) {
            this.tickTime();
        }
        if (!this.isDebug() && runsNormally) {
            final long l = this.getGameTime();
            if (!UniverseConfig.disableBlockTicking) {
                this.blockTicks.tick(l, this.paperConfig().environment.maxBlockTicks, this::tickBlock);
            }
            if (!UniverseConfig.disableFluidTicking) {
                this.fluidTicks.tick(l, this.paperConfig().environment.maxFluidTicks, this::tickFluid);
            }
        }
        if (runsNormally && UniverseConfig.ticksBetweenRaidTicking > 0 && (UniverseConfig.ticksBetweenRaidTicking == 1 || MinecraftServer.currentTick % UniverseConfig.ticksBetweenRaidTicking == 0)) {
            this.raids.tick(this);
        }
        this.getChunkSource().tick(hasTimeLeft, true);
        if (runsNormally && !UniverseConfig.disableBlockEvents) {
            this.runBlockEvents();
        }
        this.handlingTick = false;
        final boolean hasActiveTickets = !this.paperConfig().unsupportedSettings.disableWorldTickingWhenEmpty || this.chunkSource.hasActiveTickets();
        if (hasActiveTickets) {
            this.resetEmptyTime();
        }
        if (runsNormally) {
            ++this.emptyTime;
        }
        if (this.emptyTime < 300) {
            if (!UniverseConfig.disableDragonFightTicking && this.dragonFight != null && runsNormally) {
                this.dragonFight.tick();
            }
            ActivationRange.activateEntities(this);
            super.despawnMap.collect(this);
            this.globalTemptationLookup.tick(this);
            this.entityTickList.forEach(entity -> {
                entity.activatedPriorityReset = false;
                if (!entity.isRemoved() && !tickRateManager.isEntityFrozen(entity)) {
                    entity.checkDespawn();
                    final Entity vehicle = entity.getVehicle();
                    if (vehicle != null) {
                        if (!vehicle.isRemoved() && vehicle.hasPassenger(entity)) {
                            return;
                        }
                        else {
                            entity.stopRiding();
                        }
                    }
                    try {
                        this.tickNonPassenger(entity);
                    }
                    catch (final Throwable var6) {
                        final String msg = String.format("Entity threw exception at %s:%s,%s,%s", entity.level().getWorld().getName(), entity.getX(), entity.getY(), entity.getZ());
                        MinecraftServer.LOGGER.error(msg, var6);
                        this.getCraftServer().getPluginManager();
                        new ServerExceptionEvent(new ServerInternalException(msg, var6));
                        final ServerExceptionEvent serverExceptionEvent;
                        final Object o;
                        ((PluginManager)o).callEvent(serverExceptionEvent);
                        entity.discard(EntityRemoveEvent.Cause.DISCARD);
                    }
                    if (!UniverseConfig.enableParallelWorldTicking) {
                        this.moonrise$midTickTasks();
                    }
                }
                return;
            });
            super.despawnMap.clear();
            if (!UniverseConfig.disableBlockEntityTicking) {
                this.tickBlockEntities();
            }
            super.spigotConfig.currentPrimedTnt = 0;
        }
        if (UniverseConfig.legacyTrackingOrder) {
            if (UniverseConfig.enableAsynchronousTracker) {
                Thread.ofVirtual().name("universe-tracker-thread").start(() -> {
                    Threads.IS_TRACKER_THREAD.set(true);
                    try {
                        this.getChunkSource().chunkMap.newTrackerTick();
                    }
                    catch (final Exception ex) {}
                    finally {
                        Threads.IS_TRACKER_THREAD.remove();
                    }
                });
                return;
            }
            this.getChunkSource().chunkMap.newTrackerTick();
        }
        super.isThundering = (super.canHaveWeather && this.getThunderLevel(1.0f) > 0.9);
        super.isRaining = (super.canHaveWeather && this.getRainLevel(1.0f) > 0.2);
        if (this.debugSynchronizers.hasAnySubscriberFor(DebugSubscriptions.NEIGHBOR_UPDATES)) {
            super.neighborUpdater.setDebugListener(blockPos -> this.debugSynchronizers.broadcastEventToTracking(blockPos, DebugSubscriptions.NEIGHBOR_UPDATES, blockPos));
        }
        else {
            super.neighborUpdater.setDebugListener(null);
        }
        this.debugSynchronizers.tick(this.server.debugSubscribers());
        this.environmentAttributes().invalidateTickCache();
    }
    
    @Override
    public boolean shouldTickBlocksAt(final long chunkPos) {
        final NewChunkHolder holder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
        return holder != null && holder.isTickingReady();
    }
    
    protected void tickTime() {
        if (this.tickTime) {
            final long l = super.levelData.getGameTime() + 1L;
            this.serverLevelData.setGameTime(l);
            Profiler.get().push("scheduledFunctions");
            this.serverLevelData.getScheduledEvents().tick(this.server, l);
            Profiler.get().pop();
            if (this.getGameRules().get(GameRules.ADVANCE_TIME)) {
                this.setDayTime(super.levelData.getDayTime() + 1L);
            }
        }
    }
    
    public void setDayTime(final long time) {
        this.serverLevelData.setDayTime(time);
    }
    
    public long getDayCount() {
        return this.getDayTime() / 24000L;
    }
    
    public void tickCustomSpawners(final boolean spawnEnemies) {
        for (final CustomSpawner customSpawner : this.customSpawners) {
            customSpawner.tick(this, spawnEnemies);
        }
    }
    
    private void wakeUpAllPlayers() {
        this.sleepStatus.removeAllSleepers();
        for (int itr = 0, len = this.players.size(); itr < len; ++itr) {
            final Player player = this.players.get(itr);
            if (player.isSleeping()) {
                player.stopSleepInBed(false, false);
            }
        }
    }
    
    private void optimiseRandomTick(final LevelChunk chunk, final int tickSpeed) {
        final LevelChunkSection[] sections = chunk.sections;
        final SimpleThreadUnsafeRandom simpleRandom = super.simpleRandom;
        final int offsetX = chunk.regionX;
        final int offsetZ = chunk.regionZ;
        for (int sectionIndex = 0, sectionsLen = sections.length; sectionIndex < sectionsLen; ++sectionIndex) {
            final LevelChunkSection section = sections[sectionIndex];
            if (section.isRandomlyTickingBlocksStatus) {
                final ShortList tickList = section.moonrise$getTickingBlockList();
                final int offsetY = sectionIndex + super.minSectionY << 4;
                final PalettedContainer<BlockState> states = section.states;
                for (int i = 0; i < tickSpeed; ++i) {
                    final int index = simpleRandom.nextInt() & 0xFFF;
                    if (index < tickList.size()) {
                        final int location = tickList.getRaw(index);
                        final BlockState state = states.get(location);
                        state.randomTick(this, new BlockPos((location & 0xF) | offsetX, (location >>> 8 & 0xF) | offsetY, (location >>> 4 & 0xF) | offsetZ), simpleRandom);
                    }
                }
            }
        }
    }
    
    protected void resetIceAndSnowTick() {
        this.currentIceAndSnowTick = super.simpleRandom.nextInt(16);
    }
    
    public void tickChunk(final LevelChunk chunk, final int randomTickSpeed) {
        final SimpleThreadUnsafeRandom simpleRandom = super.simpleRandom;
        final int minBlockX = chunk.minBlockX;
        final int minBlockZ = chunk.minBlockZ;
        if (!super.disableIceAndSnow && (this.currentIceAndSnowTick++ & 0xF) == 0x0) {
            for (int i = 0; i < randomTickSpeed; ++i) {
                if (simpleRandom.nextInt(48) == 0) {
                    this.tickPrecipitation(this.getBlockRandomPos(minBlockX, 0, minBlockZ, 15));
                }
            }
        }
        if (!UniverseConfig.disableBlockTicking) {
            this.optimiseRandomTick(chunk, randomTickSpeed);
        }
    }
    
    public void tickThunder(final LevelChunk chunk) {
        if (!super.disableThunder && super.spigotConfig.thunderChance > 0 && this.isRaining() && this.isThundering() && chunk.shouldDoLightning(super.simpleRandom)) {
            final BlockPos blockPos = this.findLightningTargetAround(this.getBlockRandomPos(chunk.minBlockX, 0, chunk.minBlockZ, 15));
            if (this.isRainingAt(blockPos)) {
                final boolean flag = this.getGameRules().get(GameRules.SPAWN_MOBS) && super.random.nextDouble() < this.getCurrentDifficultyAt(blockPos).getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01) && !this.getBlockState(blockPos.below()).is(BlockTags.LIGHTNING_RODS);
                if (flag) {
                    final SkeletonHorse skeletonHorse = EntityType.SKELETON_HORSE.create(this, EntitySpawnReason.EVENT);
                    if (skeletonHorse != null) {
                        skeletonHorse.setTrap(true);
                        skeletonHorse.setAge(0);
                        skeletonHorse.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                        this.addFreshEntity(skeletonHorse, CreatureSpawnEvent.SpawnReason.LIGHTNING);
                    }
                }
                final LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(this, EntitySpawnReason.EVENT);
                if (lightningBolt != null) {
                    lightningBolt.snapTo(Vec3.atBottomCenterOf(blockPos));
                    lightningBolt.setVisualOnly(flag);
                    this.strikeLightning(lightningBolt, LightningStrikeEvent.Cause.WEATHER);
                }
            }
        }
    }
    
    @VisibleForTesting
    public void tickPrecipitation(final BlockPos pos) {
        final BlockPos heightmapPos = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        final BlockPos blockPos = heightmapPos.below();
        final Biome biome = this.getBiome(heightmapPos).value();
        if (biome.shouldFreeze(this, blockPos)) {
            CraftEventFactory.handleBlockFormEvent(this, blockPos, Blocks.ICE.defaultBlockState(), 3, null);
        }
        if (this.isRaining()) {
            final int i = this.getGameRules().get(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT);
            if (i > 0 && biome.shouldSnow(this, heightmapPos)) {
                final BlockState blockState = this.getBlockState(heightmapPos);
                if (blockState.is(Blocks.SNOW)) {
                    final int layersValue = blockState.getValue((Property<Integer>)SnowLayerBlock.LAYERS);
                    if (layersValue < Math.min(i, 8)) {
                        final BlockState blockState2 = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SnowLayerBlock.LAYERS, layersValue + 1);
                        Block.pushEntitiesUp(blockState, blockState2, this, heightmapPos);
                        CraftEventFactory.handleBlockFormEvent(this, heightmapPos, blockState2, 3, null);
                    }
                }
                else {
                    CraftEventFactory.handleBlockFormEvent(this, heightmapPos, Blocks.SNOW.defaultBlockState(), 3, null);
                }
            }
            final Biome.Precipitation precipitationAt = biome.getPrecipitationAt(blockPos, this.getSeaLevel());
            if (precipitationAt != Biome.Precipitation.NONE) {
                final BlockState blockState3 = this.getBlockState(blockPos);
                blockState3.getBlock().handlePrecipitation(blockState3, this, blockPos, precipitationAt);
            }
        }
    }
    
    public Optional<BlockPos> findLightningRod(final BlockPos pos) {
        final Optional<BlockPos> optional = this.getPoiManager().findClosest(poiType -> poiType.is(PoiTypes.LIGHTNING_ROD), blockPos -> blockPos.getY() == this.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) - 1, pos, 128, PoiManager.Occupancy.ANY);
        return optional.map(blockPos -> blockPos.above(1));
    }
    
    protected BlockPos findLightningTargetAround(final BlockPos pos) {
        return this.findLightningTargetAround(pos, false);
    }
    
    public BlockPos findLightningTargetAround(final BlockPos pos, final boolean returnNullWhenNoTarget) {
        BlockPos heightmapPos = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        final Optional<BlockPos> optional = this.findLightningRod(heightmapPos);
        if (optional.isPresent()) {
            return optional.get();
        }
        final AABB aabb = AABB.encapsulatingFullBlocks(heightmapPos, heightmapPos.atY(this.getMaxY() + 1)).inflate(3.0);
        final List<LivingEntity> entitiesOfClass = this.getEntitiesOfClass(LivingEntity.class, aabb, entity -> entity.isAlive() && this.canSeeSky(entity.blockPosition()) && !entity.isSpectator());
        if (!entitiesOfClass.isEmpty()) {
            return entitiesOfClass.get(super.random.nextInt(entitiesOfClass.size())).blockPosition();
        }
        if (returnNullWhenNoTarget) {
            return null;
        }
        if (heightmapPos.getY() == this.getMinY() - 1) {
            heightmapPos = heightmapPos.above(2);
        }
        return heightmapPos;
    }
    
    public boolean isHandlingTick() {
        return this.handlingTick;
    }
    
    public boolean canSleepThroughNights() {
        return this.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE) <= 100;
    }
    
    private void announceSleepStatus() {
        if (this.canSleepThroughNights() && (!this.getServer().isSingleplayer() || this.getServer().isPublished())) {
            final int i = this.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE);
            Component component;
            if (this.sleepStatus.areEnoughSleeping(i)) {
                component = Component.translatable("sleep.skipping_night");
            }
            else {
                component = Component.translatable("sleep.players_sleeping", this.sleepStatus.amountSleeping(), this.sleepStatus.sleepersNeeded(i));
            }
            for (final ServerPlayer serverPlayer : this.players) {
                serverPlayer.displayClientMessage(component, true);
            }
        }
    }
    
    public void updateSleepingPlayerList() {
        if (!UniverseConfig.disableSleepAnnounceStatus && !this.players.isEmpty() && this.sleepStatus.update(this.players)) {
            this.announceSleepStatus();
        }
    }
    
    @Override
    public ServerScoreboard getScoreboard() {
        return this.server.getScoreboard();
    }
    
    public ServerWaypointManager getWaypointManager() {
        return this.waypointManager;
    }
    
    @Override
    public DifficultyInstance getCurrentDifficultyAt(final BlockPos pos) {
        long l = 0L;
        float f = 0.0f;
        final ChunkAccess chunk = this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false);
        if (chunk != null) {
            l = chunk.getInhabitedTime();
            f = this.getMoonBrightness(pos);
        }
        return new DifficultyInstance(this.getDifficulty(), this.getDayTime(), l, f);
    }
    
    public float getMoonBrightness(final BlockPos pos) {
        final MoonPhase moonPhase = this.environmentAttributes.getValue(EnvironmentAttributes.MOON_PHASE, pos);
        return DimensionType.MOON_BRIGHTNESS_PER_PHASE[moonPhase.index()];
    }
    
    private void advanceWeatherCycle() {
        final boolean isRaining = this.isRaining();
        if (super.hasSkyLight) {
            if (this.getGameRules().get(GameRules.ADVANCE_WEATHER)) {
                int clearWeatherTime = this.serverLevelData.getClearWeatherTime();
                int thunderTime = this.serverLevelData.getThunderTime();
                int rainTime = this.serverLevelData.getRainTime();
                boolean isThundering = super.levelData.isThundering();
                boolean isRaining2 = super.levelData.isRaining();
                if (clearWeatherTime > 0) {
                    --clearWeatherTime;
                    thunderTime = (isThundering ? 0 : 1);
                    rainTime = (isRaining2 ? 0 : 1);
                    isThundering = false;
                    isRaining2 = false;
                }
                else {
                    if (thunderTime > 0) {
                        if (--thunderTime == 0) {
                            isThundering = !isThundering;
                        }
                    }
                    else if (isThundering) {
                        thunderTime = ServerLevel.THUNDER_DURATION.sample(super.random);
                    }
                    else {
                        thunderTime = ServerLevel.THUNDER_DELAY.sample(super.random);
                    }
                    if (rainTime > 0) {
                        if (--rainTime == 0) {
                            isRaining2 = !isRaining2;
                        }
                    }
                    else if (isRaining2) {
                        rainTime = ServerLevel.RAIN_DURATION.sample(super.random);
                    }
                    else {
                        rainTime = ServerLevel.RAIN_DELAY.sample(super.random);
                    }
                }
                this.serverLevelData.setThunderTime(thunderTime);
                this.serverLevelData.setRainTime(rainTime);
                this.serverLevelData.setClearWeatherTime(clearWeatherTime);
                this.serverLevelData.setThundering(isThundering, ThunderChangeEvent.Cause.NATURAL);
                this.serverLevelData.setRaining(isRaining2, WeatherChangeEvent.Cause.NATURAL);
            }
            super.oThunderLevel = super.thunderLevel;
            if (super.levelData.isThundering()) {
                super.thunderLevel += 0.01f;
            }
            else {
                super.thunderLevel -= 0.01f;
            }
            super.thunderLevel = Mth.clamp(super.thunderLevel, 0.0f, 1.0f);
            super.oRainLevel = super.rainLevel;
            if (super.levelData.isRaining()) {
                super.rainLevel += 0.01f;
            }
            else {
                super.rainLevel -= 0.01f;
            }
            super.rainLevel = Mth.clamp(super.rainLevel, 0.0f, 1.0f);
        }
        for (final ServerPlayer player : this.players) {
            if (player.level() == this) {
                player.tickWeather();
            }
        }
        if (isRaining != this.isRaining()) {
            for (final ServerPlayer player : this.players) {
                if (player.level() == this) {
                    player.setPlayerWeather(isRaining ? WeatherType.CLEAR : WeatherType.DOWNFALL, false);
                }
            }
        }
        for (final ServerPlayer player : this.players) {
            if (player.level() == this) {
                player.updateWeather(super.oRainLevel, super.rainLevel, super.oThunderLevel, super.thunderLevel);
            }
        }
    }
    
    @VisibleForTesting
    public void resetWeatherCycle() {
        this.serverLevelData.setRaining(false, WeatherChangeEvent.Cause.SLEEP);
        if (!this.serverLevelData.isRaining()) {
            this.serverLevelData.setRainTime(0);
        }
        this.serverLevelData.setThundering(false, ThunderChangeEvent.Cause.SLEEP);
        if (!this.serverLevelData.isThundering()) {
            this.serverLevelData.setThunderTime(0);
        }
    }
    
    public void resetEmptyTime() {
        this.emptyTime = 0;
    }
    
    private void tickFluid(final BlockPos pos, final Fluid fluid) {
        final BlockState blockState = this.getBlockState(pos);
        final FluidState fluidState = blockState.getFluidState();
        if (fluidState.is(fluid)) {
            fluidState.tick(this, pos, blockState);
        }
        if (!UniverseConfig.enableParallelWorldTicking) {
            final long tickedBlocksOrFluids = this.tickedBlocksOrFluids + 1L;
            this.tickedBlocksOrFluids = tickedBlocksOrFluids;
            if ((tickedBlocksOrFluids & 0x7L) != 0x0L) {
                this.server.moonrise$executeMidTickTasks();
            }
        }
    }
    
    private void tickBlock(final BlockPos pos, final Block block) {
        final BlockState blockState = this.getBlockState(pos);
        if (blockState.is(block)) {
            blockState.tick(this, pos, super.random);
        }
        if (!UniverseConfig.enableParallelWorldTicking) {
            final long tickedBlocksOrFluids = this.tickedBlocksOrFluids + 1L;
            this.tickedBlocksOrFluids = tickedBlocksOrFluids;
            if ((tickedBlocksOrFluids & 0x7L) != 0x0L) {
                this.server.moonrise$executeMidTickTasks();
            }
        }
    }
    
    public static List<Entity> getCurrentlyTickingEntities() {
        return Collections.emptyList();
    }
    
    public void tickNonPassenger(final Entity entity) {
        TickThread.ensureTickThread("Cannot tick an entity off-main");
        entity.setOldPosAndRot();
        ++entity.tickCount;
        ++entity.totalEntityAge;
        final boolean isActive = ActivationRange.checkIfActive(entity);
        if (!entity.disabledTicking) {
            if (isActive) {
                if (!entity.skipTickloop) {
                    entity.tick();
                    entity.postTick();
                }
            }
            else {
                entity.distanceToNearestPlayer = Float.MAX_VALUE;
                entity.inactiveTick();
            }
        }
        for (final Entity entity2 : entity.getPassengers()) {
            if (!entity2.disabledTicking) {
                this.tickPassenger(entity, entity2, isActive);
            }
        }
    }
    
    private void tickPassenger(final Entity ridingEntity, final Entity passengerEntity, final boolean isActive) {
        if (passengerEntity.isRemoved() || passengerEntity.getVehicle() != ridingEntity) {
            passengerEntity.stopRiding();
        }
        else if (passengerEntity instanceof Player || this.entityTickList.contains(passengerEntity)) {
            passengerEntity.setOldPosAndRot();
            ++passengerEntity.tickCount;
            ++passengerEntity.totalEntityAge;
            if (isActive) {
                passengerEntity.rideTick();
                passengerEntity.postTick();
            }
            else {
                passengerEntity.setDeltaMovement(Vec3.ZERO);
                passengerEntity.inactiveTick();
                ridingEntity.positionRider(passengerEntity);
            }
            for (final Entity entity : passengerEntity.getPassengers()) {
                this.tickPassenger(passengerEntity, entity, isActive);
            }
        }
    }
    
    public void updateNeighboursOnBlockSet(final BlockPos pos, final BlockState state) {
        final BlockState blockState = this.getBlockState(pos);
        final Block block = blockState.getBlock();
        final boolean flag = !state.is(block);
        if (flag) {
            state.affectNeighborsAfterRemoval(this, pos, false);
        }
        this.updateNeighborsAt(pos, blockState.getBlock());
        if (blockState.hasAnalogOutputSignal()) {
            this.updateNeighbourForOutputSignal(pos, block);
        }
    }
    
    @Override
    public boolean mayInteract(final Entity entity, final BlockPos pos) {
        if (entity instanceof final Player player) {
            if (this.server.isUnderSpawnProtection(this, pos, player) || !this.getWorldBorder().isWithinBounds(pos)) {
                final boolean b = true;
                return !b;
            }
        }
        final boolean b = false;
        return !b;
    }
    
    public void saveIncrementally(final boolean doFull) {
        if (doFull) {
            if (Bukkit.isPrimaryThread()) {
                Bukkit.getPluginManager().callEvent(new WorldSaveEvent(this.getWorld()));
            }
            else {
                this.server.submit(() -> Bukkit.getPluginManager().callEvent(new WorldSaveEvent(this.getWorld()))).join();
            }
        }
        if (doFull) {
            this.saveLevelData(false);
        }
        if (doFull) {
            this.serverLevelData.setCustomBossEvents(this.server.getCustomBossEvents().save(this.registryAccess()));
            this.levelStorageAccess.saveDataTag(this.server.registryAccess(), this.serverLevelData, this.server.getPlayerList().getSingleplayerData());
        }
    }
    
    public void save(final ProgressListener progress, final boolean flush, final boolean skipSave) {
        this.save(progress, flush, skipSave, false);
    }
    
    public void save(final ProgressListener progress, final boolean flush, final boolean skipSave, final boolean close) {
        final ServerChunkCache chunkSource = this.getChunkSource();
        if (!skipSave) {
            Bukkit.getPluginManager().callEvent(new WorldSaveEvent(this.getWorld()));
            if (progress != null) {
                progress.progressStartNoAbort(Component.translatable("menu.savingLevel"));
            }
            this.saveLevelData(flush);
            if (progress != null) {
                progress.progressStage(Component.translatable("menu.savingChunks"));
            }
            if (!close) {
                chunkSource.save(flush);
            }
        }
        if (close) {
            try {
                chunkSource.close(!skipSave);
            }
            catch (final IOException never) {
                throw new RuntimeException(never);
            }
        }
        final ServerLevel serverLevel1 = this;
        this.serverLevelData.setCustomBossEvents(this.server.getCustomBossEvents().save(this.registryAccess()));
        this.levelStorageAccess.saveDataTag(this.server.registryAccess(), this.serverLevelData, this.server.getPlayerList().getSingleplayerData());
    }
    
    private void saveLevelData(final boolean join) {
        if (this.dragonFight != null) {
            this.serverLevelData.setEndDragonFightData(this.dragonFight.saveData());
        }
        final DimensionDataStorage dataStorage = this.getChunkSource().getDataStorage();
        if (join) {
            dataStorage.saveAndJoin();
        }
        else {
            dataStorage.scheduleSave();
        }
    }
    
    public <T extends Entity> List<? extends T> getEntities(final EntityTypeTest<Entity, T> typeTest, final Predicate<? super T> predicate) {
        final List<T> list = (List<T>)Lists.newArrayList();
        this.getEntities(typeTest, predicate, list);
        return (List<? extends T>)list;
    }
    
    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> typeTest, final Predicate<? super T> predicate, final List<? super T> output) {
        this.getEntities(typeTest, predicate, output, Integer.MAX_VALUE);
    }
    
    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> typeTest, final Predicate<? super T> predicate, final List<? super T> output, final int maxResults) {
        this.getEntities().get(typeTest, entity -> {
            if (predicate.test(entity)) {
                output.add(entity);
                if (output.size() >= maxResults) {
                    return AbortableIterationConsumer.Continuation.ABORT;
                }
            }
            return AbortableIterationConsumer.Continuation.CONTINUE;
        });
    }
    
    public List<? extends EnderDragon> getDragons() {
        return (List<? extends EnderDragon>)this.getEntities((EntityTypeTest<Entity, Entity>)EntityType.ENDER_DRAGON, LivingEntity::isAlive);
    }
    
    public List<ServerPlayer> getPlayers(final Predicate<? super ServerPlayer> predicate) {
        return this.getPlayers(predicate, Integer.MAX_VALUE);
    }
    
    public List<ServerPlayer> getPlayers(final Predicate<? super ServerPlayer> predicate, final int maxResults) {
        final List<ServerPlayer> list = (List<ServerPlayer>)Lists.newArrayList();
        for (final ServerPlayer serverPlayer : this.players) {
            if (predicate.test(serverPlayer)) {
                list.add(serverPlayer);
                if (list.size() >= maxResults) {
                    return list;
                }
                continue;
            }
        }
        return list;
    }
    
    public ServerPlayer getRandomPlayer() {
        final List<ServerPlayer> players = this.getPlayers(LivingEntity::isAlive);
        return players.isEmpty() ? null : players.get(super.random.nextInt(players.size()));
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity) {
        return this.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    @Override
    public boolean addFreshEntity(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        return this.addEntity(entity, reason);
    }
    
    public boolean addWithUUID(final Entity entity) {
        return this.addWithUUID(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    public boolean addWithUUID(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        return this.addEntity(entity, reason);
    }
    
    public void addDuringTeleport(final Entity entity) {
        this.addDuringTeleport(entity, null);
    }
    
    public void addDuringTeleport(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            this.addPlayer(serverPlayer);
        }
        else {
            this.addEntity(entity, reason);
        }
    }
    
    public void addNewPlayer(final ServerPlayer player) {
        this.addPlayer(player);
    }
    
    public void addRespawnedPlayer(final ServerPlayer player) {
        this.addPlayer(player);
    }
    
    private void addPlayer(final ServerPlayer player) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this, "Cannot add player off-main");
        }
        final Entity entity = this.getEntity(player.getUUID());
        if (entity != null) {
            ServerLevel.LOGGER.warn("Force-added player with duplicate UUID {}", player.getUUID());
            entity.unRide();
            this.removePlayerImmediately((ServerPlayer)entity, Entity.RemovalReason.DISCARDED);
        }
        this.moonrise$getEntityLookup().addNewEntity(player);
    }
    
    private boolean addEntity(final Entity entity, final CreatureSpawnEvent.SpawnReason spawnReason) {
        if (super.inUnloadState) {
            throw new IllegalStateException("Adding entity while server is in unload state");
        }
        TickThread.ensureTickThread(this, "Cannot add entity off-main");
        entity.generation = false;
        if (entity.valid) {
            MinecraftServer.LOGGER.error("Attempted Double World add on {}", entity, new Throwable());
            return true;
        }
        if (entity.spawnReason == null) {
            entity.spawnReason = spawnReason;
        }
        if (entity.isRemoved()) {
            return false;
        }
        if (entity instanceof final ItemEntity itemEntity) {
            if (itemEntity.getItem().isEmpty()) {
                return false;
            }
        }
        if (super.captureDrops != null && entity instanceof ItemEntity) {
            super.captureDrops.add(entity);
            return true;
        }
        return (spawnReason == null || CraftEventFactory.doEntityAddEventCalling(this, entity, spawnReason)) && this.moonrise$getEntityLookup().addNewEntity(entity);
    }
    
    public boolean tryAddFreshEntityWithPassengers(final Entity entity) {
        return this.tryAddFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    public boolean tryAddFreshEntityWithPassengers(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        final Stream<Object> map = entity.getSelfAndPassengers().map((Function<? super Entity, ?>)Entity::getUUID);
        final EntityLookup moonrise$getEntityLookup = this.moonrise$getEntityLookup();
        Objects.requireNonNull(moonrise$getEntityLookup);
        if (map.anyMatch((Predicate<? super Object>)moonrise$getEntityLookup::hasEntity)) {
            return false;
        }
        this.addFreshEntityWithPassengers(entity, reason);
        return true;
    }
    
    public void unload(final LevelChunk chunk) {
        for (final BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (blockEntity instanceof final Container container) {
                for (final HumanEntity human : Lists.newArrayList((Iterable<? extends HumanEntity>)container.getViewers())) {
                    ((CraftHumanEntity)human).getHandle().closeUnloadedInventory(InventoryCloseEvent.Reason.UNLOADED);
                }
            }
        }
        chunk.clearAllBlockEntities();
        chunk.unregisterTickContainerFromLevel(this);
        this.debugSynchronizers.dropChunk(chunk.getPos());
    }
    
    public void removePlayerImmediately(final ServerPlayer player, final Entity.RemovalReason reason) {
        player.remove(reason, null);
    }
    
    public boolean strikeLightning(final Entity entitylightning) {
        return this.strikeLightning(entitylightning, LightningStrikeEvent.Cause.UNKNOWN);
    }
    
    public boolean strikeLightning(final Entity entitylightning, final LightningStrikeEvent.Cause cause) {
        final LightningStrikeEvent lightning = CraftEventFactory.callLightningStrikeEvent((LightningStrike)entitylightning.getBukkitEntity(), cause);
        return !lightning.isCancelled() && this.addFreshEntity(entitylightning);
    }
    
    @Override
    public void destroyBlockProgress(final int breakerId, final BlockPos pos, final int progress) {
        Player breakerPlayer = null;
        final Entity entity = this.getEntity(breakerId);
        if (entity instanceof final Player player) {
            breakerPlayer = player;
        }
        if (entity != null) {
            final float progressFloat = Mth.clamp(progress, 0, 10) / 10.0f;
            final CraftBlock bukkitBlock = CraftBlock.at(this, pos);
            new BlockBreakProgressUpdateEvent(bukkitBlock, progressFloat, entity.getBukkitEntity()).callEvent();
        }
        ClientboundBlockDestructionPacket packet = null;
        for (final ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
            if (serverPlayer.level() == this && serverPlayer.getId() != breakerId) {
                final double d = pos.getX() - serverPlayer.getX();
                final double d2 = pos.getY() - serverPlayer.getY();
                final double d3 = pos.getZ() - serverPlayer.getZ();
                if (breakerPlayer != null && !serverPlayer.getBukkitEntity().canSee(breakerPlayer.getBukkitEntity())) {
                    continue;
                }
                if (d * d + d2 * d2 + d3 * d3 >= 1024.0) {
                    continue;
                }
                if (packet == null) {
                    packet = new ClientboundBlockDestructionPacket(breakerId, pos, progress);
                }
                serverPlayer.connection.send(packet);
            }
        }
    }
    
    @Override
    public void playSeededSound(final Entity entity, final double x, final double y, final double z, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        final PlayerList playerList = this.server.getPlayerList();
        Player except;
        if (entity instanceof final Player player2) {
            final Player player = except = player2;
        }
        else {
            except = null;
        }
        playerList.broadcast(except, x, y, z, sound.value().getRange(volume), this.dimension(), new ClientboundSoundPacket(sound, source, x, y, z, volume, pitch, seed));
    }
    
    @Override
    public void playSeededSound(final Entity entity, final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        final PlayerList playerList = this.server.getPlayerList();
        Player except;
        if (entity instanceof final Player player2) {
            final Player player = except = player2;
        }
        else {
            except = null;
        }
        playerList.broadcast(except, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(), sound.value().getRange(volume), this.dimension(), new ClientboundSoundEntityPacket(sound, source, sourceEntity, volume, pitch, seed));
    }
    
    @Override
    public void globalLevelEvent(final int id, final BlockPos pos, final int data) {
        if (this.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS)) {
            this.server.getPlayerList().getPlayers().forEach(player -> {
                Vec3 vec4;
                if (player.level() == this) {
                    final Vec3 vec3 = Vec3.atCenterOf(pos);
                    if (player.distanceToSqr(vec3) < Mth.square(32)) {
                        vec4 = vec3;
                    }
                    else {
                        final Vec3 vec5 = vec3.subtract(player.position()).normalize();
                        vec4 = player.position().add(vec5.scale(32.0));
                    }
                }
                else {
                    vec4 = player.position();
                }
                player.connection.send(new ClientboundLevelEventPacket(id, BlockPos.containing(vec4), data, true));
            });
        }
        else {
            this.levelEvent(null, id, pos, data);
        }
    }
    
    @Override
    public void levelEvent(final Entity entity, final int type, final BlockPos pos, final int data) {
        final PlayerList playerList = this.server.getPlayerList();
        Player except;
        if (entity instanceof final Player player2) {
            final Player player = except = player2;
        }
        else {
            except = null;
        }
        playerList.broadcast(except, pos.getX(), pos.getY(), pos.getZ(), 64.0, this.dimension(), new ClientboundLevelEventPacket(type, pos, data, false));
    }
    
    public int getLogicalHeight() {
        return this.dimensionType().logicalHeight();
    }
    
    @Override
    public void gameEvent(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context) {
        if (UniverseConfig.disableWardenSpawnTracking) {
            return;
        }
        if (this.getChunkIfLoadedImmediately(Mth.floor(pos.x) >> 4, Mth.floor(pos.z) >> 4) == null) {
            return;
        }
        this.gameEventDispatcher.post(gameEvent, pos, context);
    }
    
    @Override
    public void sendBlockUpdated(final BlockPos pos, final BlockState oldState, final BlockState newState, final int flags) {
        if (this.isUpdatingNavigations) {
            final String string = "recursive call to sendBlockUpdated";
            Util.logAndPauseIfInIde("recursive call to sendBlockUpdated", new IllegalStateException("recursive call to sendBlockUpdated"));
        }
        this.getChunkSource().blockChanged(pos);
        this.pathTypesByPosCache.invalidate(pos);
        if (super.updatePathfindingOnBlockUpdate) {
            final VoxelShape collisionShape = oldState.getCollisionShape(this, pos);
            final VoxelShape collisionShape2 = newState.getCollisionShape(this, pos);
            if (Shapes.joinIsNotEmpty(collisionShape, collisionShape2, BooleanOp.NOT_SAME)) {
                final PathNavigation[] list = new PathNavigation[this.navigatingMobs.size()];
                int listLen = 0;
                try {
                    for (final Mob mob : this.navigatingMobs) {
                        final PathNavigation navigation = mob.getNavigation();
                        if (navigation.shouldRecomputePath(pos)) {
                            list[listLen++] = navigation;
                        }
                    }
                }
                catch (final ConcurrentModificationException concurrentModificationException) {
                    this.sendBlockUpdated(pos, oldState, newState, flags);
                    return;
                }
                try {
                    this.isUpdatingNavigations = true;
                    for (int itr = 0; itr < listLen; ++itr) {
                        list[itr].recomputePath();
                    }
                }
                finally {
                    this.isUpdatingNavigations = false;
                }
            }
        }
    }
    
    @Override
    public void updateNeighborsAt(final BlockPos pos, final Block block) {
        if (super.populating) {
            return;
        }
        if (super.captureBlockStates) {
            return;
        }
        this.updateNeighborsAt(pos, block, ExperimentalRedstoneUtils.initialOrientation(this, null, null));
    }
    
    @Override
    public void updateNeighborsAt(final BlockPos pos, final Block block, final Orientation orientation) {
        if (super.captureBlockStates) {
            return;
        }
        super.neighborUpdater.updateNeighborsAtExceptFromFacing(pos, block, null, orientation);
    }
    
    @Override
    public void updateNeighborsAtExceptFromFacing(final BlockPos pos, final Block block, final Direction facing, final Orientation orientation) {
        super.neighborUpdater.updateNeighborsAtExceptFromFacing(pos, block, facing, orientation);
    }
    
    @Override
    public void neighborChanged(final BlockPos pos, final Block block, final Orientation orientation) {
        super.neighborUpdater.neighborChanged(pos, block, orientation);
    }
    
    @Override
    public void neighborChanged(final BlockState state, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        super.neighborUpdater.neighborChanged(state, pos, block, orientation, movedByPiston);
    }
    
    @Override
    public void broadcastEntityEvent(final Entity entity, final byte state) {
        this.getChunkSource().sendToTrackingPlayersAndSelf(entity, new ClientboundEntityEventPacket(entity, state));
    }
    
    @Override
    public void broadcastDamageEvent(final Entity entity, final DamageSource damageSource) {
        this.getChunkSource().sendToTrackingPlayersAndSelf(entity, new ClientboundDamageEventPacket(entity, damageSource));
    }
    
    @Override
    public ServerChunkCache getChunkSource() {
        return this.chunkSource;
    }
    
    @Override
    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float radius, final boolean fire, final ExplosionInteraction explosionInteraction, final ParticleOptions smallExplosionParticles, final ParticleOptions largeExplosionParticles, final WeightedList<ExplosionParticleInfo> blockParticles, final Holder<SoundEvent> explosionSound) {
        this.explode0(source, damageSource, damageCalculator, x, y, z, radius, fire, explosionInteraction, smallExplosionParticles, largeExplosionParticles, blockParticles, explosionSound);
    }
    
    public ServerExplosion explode0(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float radius, final boolean fire, final ExplosionInteraction explosionInteraction, final ParticleOptions smallExplosionParticles, final ParticleOptions largeExplosionParticles, final WeightedList<ExplosionParticleInfo> blockParticles, final Holder<SoundEvent> explosionSound) {
        return this.explode0(source, damageSource, damageCalculator, x, y, z, radius, fire, explosionInteraction, smallExplosionParticles, largeExplosionParticles, blockParticles, explosionSound, null);
    }
    
    public ServerExplosion explode0(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float radius, final boolean fire, final ExplosionInteraction explosionInteraction, final ParticleOptions smallExplosionParticles, final ParticleOptions largeExplosionParticles, final WeightedList<ExplosionParticleInfo> blockParticles, final Holder<SoundEvent> explosionSound, final Consumer<ServerExplosion> configurator) {
        final Explosion.BlockInteraction blockInteraction = switch (explosionInteraction) {
            default -> throw new MatchException(null, null);
            case NONE -> Explosion.BlockInteraction.KEEP;
            case BLOCK -> this.getDestroyType(GameRules.BLOCK_EXPLOSION_DROP_DECAY);
            case MOB -> this.getGameRules().get(GameRules.MOB_GRIEFING) ? this.getDestroyType(GameRules.MOB_EXPLOSION_DROP_DECAY) : Explosion.BlockInteraction.KEEP;
            case TNT -> this.getDestroyType(GameRules.TNT_EXPLOSION_DROP_DECAY);
            case TRIGGER -> Explosion.BlockInteraction.TRIGGER_BLOCK;
            case STANDARD -> Explosion.BlockInteraction.DESTROY;
        };
        final Vec3 vec3 = new Vec3(x, y, z);
        final ServerExplosion serverExplosion = new ServerExplosion(this, source, damageSource, damageCalculator, vec3, radius, fire, blockInteraction);
        if (configurator != null) {
            configurator.accept(serverExplosion);
        }
        final int i = serverExplosion.explode();
        if (serverExplosion.wasCanceled) {
            return serverExplosion;
        }
        final ParticleOptions particleOptions = serverExplosion.isSmall() ? smallExplosionParticles : largeExplosionParticles;
        for (final ServerPlayer serverPlayer : this.players) {
            if (serverPlayer.distanceToSqr(vec3) < 4096.0) {
                final Optional<Vec3> optional = Optional.ofNullable(serverExplosion.getHitPlayers().get(serverPlayer));
                serverPlayer.connection.send(new ClientboundExplodePacket(vec3, radius, i, optional, particleOptions, explosionSound, blockParticles));
            }
        }
        return serverExplosion;
    }
    
    private Explosion.BlockInteraction getDestroyType(final GameRule<Boolean> decayGameRule) {
        return this.getGameRules().get(decayGameRule) ? Explosion.BlockInteraction.DESTROY_WITH_DECAY : Explosion.BlockInteraction.DESTROY;
    }
    
    @Override
    public void blockEvent(final BlockPos pos, final Block block, final int eventId, final int eventParam) {
        this.blockEvents.add(new BlockEventData(pos, block, eventId, eventParam));
    }
    
    private void runBlockEvents() {
        this.blockEventsToReschedule.clear();
        while (!this.blockEvents.isEmpty()) {
            final BlockEventData blockEventData = this.blockEvents.removeFirst();
            if (this.shouldTickBlocksAt(blockEventData.pos())) {
                if (!this.doBlockEvent(blockEventData)) {
                    continue;
                }
                this.server.getPlayerList().broadcast(null, blockEventData.pos().getX(), blockEventData.pos().getY(), blockEventData.pos().getZ(), 64.0, this.dimension(), new ClientboundBlockEventPacket(blockEventData.pos(), blockEventData.block(), blockEventData.paramA(), blockEventData.paramB()));
            }
            else {
                this.blockEventsToReschedule.add(blockEventData);
            }
        }
        this.blockEvents.addAll(this.blockEventsToReschedule);
    }
    
    private boolean doBlockEvent(final BlockEventData event) {
        final BlockState blockState = this.getBlockState(event.pos());
        return blockState.is(event.block()) && blockState.triggerEvent(this, event.pos(), event.paramA(), event.paramB());
    }
    
    @Override
    public LevelTicks<Block> getBlockTicks() {
        return this.blockTicks;
    }
    
    @Override
    public LevelTicks<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }
    
    @Override
    public MinecraftServer getServer() {
        return this.server;
    }
    
    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }
    
    public StructureTemplateManager getStructureManager() {
        return this.server.getStructureManager();
    }
    
    public <T extends ParticleOptions> int sendParticles(final T options, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        return this.sendParticlesSource(null, options, false, false, x, y, z, count, xDist, yDist, zDist, speed);
    }
    
    public <T extends ParticleOptions> int sendParticles(final T options, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        return this.sendParticlesSource(null, options, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed);
    }
    
    public <T extends ParticleOptions> int sendParticlesSource(final Entity sender, final T options, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        return this.sendParticlesSource(this.players, sender, options, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed);
    }
    
    public <T extends ParticleOptions> int sendParticlesSource(final List<ServerPlayer> receivers, final Entity sender, final T options, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        final ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = new ClientboundLevelParticlesPacket((T)options, overrideLimiter, alwaysShow, x, y, z, (float)xDist, (float)yDist, (float)zDist, (float)speed, count);
        int i = 0;
        for (int i2 = 0; i2 < receivers.size(); ++i2) {
            final ServerPlayer serverPlayer = receivers.get(i2);
            if (sender == null || serverPlayer.getBukkitEntity().canSee(sender.getBukkitEntity())) {
                if (this.sendParticles(serverPlayer, overrideLimiter, x, y, z, clientboundLevelParticlesPacket)) {
                    ++i;
                }
            }
        }
        return i;
    }
    
    public <T extends ParticleOptions> boolean sendParticles(final ServerPlayer player, final T particle, final boolean overrideLimiter, final boolean alwaysShow, final double posX, final double posY, final double posZ, final int count, final double xDist, final double yDist, final double zDist, final double maxSpeed) {
        final Packet<?> packet = new ClientboundLevelParticlesPacket((T)particle, overrideLimiter, alwaysShow, posX, posY, posZ, (float)xDist, (float)yDist, (float)zDist, (float)maxSpeed, count);
        return this.sendParticles(player, overrideLimiter, posX, posY, posZ, packet);
    }
    
    private boolean sendParticles(final ServerPlayer player, final boolean overrideLimiter, final double x, final double y, final double z, final Packet<?> packet) {
        if (player.level() != this) {
            return false;
        }
        final BlockPos blockPos = player.blockPosition();
        if (blockPos.closerToCenterThan(new Vec3(x, y, z), overrideLimiter ? 512.0 : 32.0)) {
            player.connection.send(packet);
            return true;
        }
        return false;
    }
    
    @Override
    public Entity getEntity(final int id) {
        return this.getEntities().get(id);
    }
    
    @Override
    public Entity getEntityInAnyDimension(final UUID id) {
        final Entity entity = this.getEntity(id);
        if (entity != null) {
            return entity;
        }
        for (final ServerLevel serverLevel : this.getServer().levelsArray) {
            if (serverLevel != this) {
                final Entity entity2 = serverLevel.getEntity(id);
                if (entity2 != null) {
                    return entity2;
                }
            }
        }
        return null;
    }
    
    @Override
    public Player getPlayerInAnyDimension(final UUID id) {
        return this.getServer().getPlayerList().getPlayer(id);
    }
    
    @Deprecated
    public Entity getEntityOrPart(final int id) {
        final Entity entity = this.getEntities().get(id);
        return (entity != null) ? entity : this.dragonParts.get(id);
    }
    
    @Override
    public Collection<EnderDragonPart> dragonParts() {
        return this.dragonParts.values();
    }
    
    public BlockPos findNearestMapStructure(final TagKey<Structure> structureTag, final BlockPos pos, final int radius, final boolean skipKnownStructures) {
        if (!this.serverLevelData.worldGenOptions().generateStructures()) {
            return null;
        }
        final Optional<HolderSet.Named<Structure>> optional = this.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.STRUCTURE).get(structureTag);
        if (optional.isEmpty()) {
            return null;
        }
        final Pair<BlockPos, Holder<Structure>> pair = this.getChunkSource().getGenerator().findNearestMapStructure(this, optional.get(), pos, radius, skipKnownStructures);
        return (pair != null) ? pair.getFirst() : null;
    }
    
    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(final Predicate<Holder<Biome>> biomePredicate, final BlockPos pos, final int radius, final int horizontalStep, final int verticalStep) {
        return this.getChunkSource().getGenerator().getBiomeSource().findClosestBiome3d(pos, radius, horizontalStep, verticalStep, biomePredicate, this.getChunkSource().randomState().sampler(), this);
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        if (this.cachedWorldBorder == null) {
            this.cachedWorldBorder = this.getDataStorage().computeIfAbsent(WorldBorder.TYPE);
        }
        this.cachedWorldBorder.applyInitialSettings(super.levelData.getGameTime());
        return this.cachedWorldBorder;
    }
    
    @Override
    public RecipeManager recipeAccess() {
        return this.server.getRecipeManager();
    }
    
    @Override
    public TickRateManager tickRateManager() {
        return this.server.tickRateManager();
    }
    
    @Override
    public boolean noSave() {
        return this.noSave;
    }
    
    public DimensionDataStorage getDataStorage() {
        return this.getChunkSource().getDataStorage();
    }
    
    @Override
    public MapItemSavedData getMapData(final MapId mapId) {
        final DimensionDataStorage storage = this.getServer().overworld().getDataStorage();
        final MapItemSavedData ret = storage.read(MapItemSavedData.type(mapId), fromDisk -> {
            if (fromDisk == null) {
                return;
            }
            else {
                fromDisk.id = mapId;
                new MapInitializeEvent(fromDisk.mapView).callEvent();
                return;
            }
        });
        if (ret != null) {
            ret.id = mapId;
        }
        return ret;
    }
    
    public void setMapData(final MapId mapId, final MapItemSavedData data) {
        data.id = mapId;
        final MapInitializeEvent event = new MapInitializeEvent(data.mapView);
        event.callEvent();
        this.getServer().overworld().getDataStorage().set(MapItemSavedData.type(mapId), data);
    }
    
    public MapId getFreeMapId() {
        return this.getServer().overworld().getDataStorage().computeIfAbsent(MapIndex.TYPE).getNextMapId();
    }
    
    @Override
    public void setRespawnData(final LevelData.RespawnData respawnData) {
        if (!this.serverLevelData.getRespawnData().positionEquals(respawnData)) {
            final Location previousLocation = this.getWorld().getSpawnLocation();
            this.serverLevelData.setSpawn(respawnData);
            this.server.getPlayerList().broadcastAll(new ClientboundSetDefaultSpawnPositionPacket(respawnData), this.dimension());
            this.server.updateEffectiveRespawnData();
            new SpawnChangeEvent(this.getWorld(), previousLocation).callEvent();
        }
        if (this.server.overworld().serverLevelData.respawnDimension != this.dimension()) {
            this.server.overworld().serverLevelData.respawnDimension = this.dimension();
            this.server.updateEffectiveRespawnData();
        }
    }
    
    @Override
    public LevelData.RespawnData getRespawnData() {
        return this.getServer().getRespawnData();
    }
    
    public LongSet getForceLoadedChunks() {
        return this.chunkSource.getForceLoadedChunks();
    }
    
    public boolean setChunkForced(final int chunkX, final int chunkZ, final boolean add) {
        final boolean flag = this.chunkSource.updateChunkForced(new ChunkPos(chunkX, chunkZ), add);
        if (add && flag) {
            this.getChunk(chunkX, chunkZ);
        }
        return flag;
    }
    
    @Override
    public List<ServerPlayer> players() {
        return this.players;
    }
    
    @Override
    public void updatePOIOnBlockStateChange(final BlockPos pos, final BlockState oldState, final BlockState newState) {
        final Optional<Holder<PoiType>> optional = PoiTypes.forState(oldState);
        final Optional<Holder<PoiType>> optional2 = PoiTypes.forState(newState);
        if (!Objects.equals(optional, optional2)) {
            final BlockPos blockPos = pos.immutable();
            optional.ifPresent(holder -> this.getServer().execute(() -> {
                this.getPoiManager().remove(blockPos);
                this.debugSynchronizers.dropPoi(blockPos);
            }));
            optional2.ifPresent(holder -> this.getServer().execute(() -> {
                if (optional.isEmpty() && this.getPoiManager().exists(blockPos, ignored -> true)) {
                    this.getPoiManager().remove(blockPos);
                }
                final PoiRecord poiRecord = this.getPoiManager().add(blockPos, holder);
                if (poiRecord != null) {
                    this.debugSynchronizers.registerPoi(poiRecord);
                }
            }));
        }
    }
    
    public PoiManager getPoiManager() {
        return this.getChunkSource().getPoiManager();
    }
    
    public boolean isVillage(final BlockPos pos) {
        return this.isCloseToVillage(pos, 1);
    }
    
    public boolean isVillage(final SectionPos pos) {
        return this.isVillage(pos.center());
    }
    
    public boolean isCloseToVillage(final BlockPos pos, final int sections) {
        return sections <= 6 && this.sectionsToVillage(SectionPos.of(pos)) <= sections;
    }
    
    public int sectionsToVillage(final SectionPos pos) {
        return this.getPoiManager().sectionsToVillage(pos);
    }
    
    public Raids getRaids() {
        return this.raids;
    }
    
    public Raid getRaidAt(final BlockPos pos) {
        return this.raids.getNearbyRaid(pos, 9216);
    }
    
    public boolean isRaided(final BlockPos pos) {
        return this.getRaidAt(pos) != null;
    }
    
    public void onReputationEvent(final ReputationEventType type, final Entity target, final ReputationEventHandler host) {
        host.onReputationEventFrom(type, target);
    }
    
    public void saveDebugReport(final Path path) throws IOException {
        final ChunkMap chunkMap = this.getChunkSource().chunkMap;
        final Writer bufferedWriter = Files.newBufferedWriter(path.resolve("stats.txt"), new OpenOption[0]);
        try {
            bufferedWriter.write(String.format(Locale.ROOT, "spawning_chunks: %d\n", chunkMap.getDistanceManager().getNaturalSpawnChunkCount()));
            final NaturalSpawner.SpawnState lastSpawnState = this.getChunkSource().getLastSpawnState();
            if (lastSpawnState != null) {
                for (final Object2IntMap.Entry<MobCategory> entry : lastSpawnState.getMobCategoryCounts().object2IntEntrySet()) {
                    bufferedWriter.write(String.format(Locale.ROOT, "spawn_count.%s: %d\n", entry.getKey().getName(), entry.getIntValue()));
                }
            }
            bufferedWriter.write(String.format(Locale.ROOT, "entities: %s\n", this.moonrise$getEntityLookup().getDebugInfo()));
            bufferedWriter.write(String.format(Locale.ROOT, "block_entity_tickers: %d\n", super.blockEntityTickers.size()));
            bufferedWriter.write(String.format(Locale.ROOT, "block_ticks: %d\n", this.getBlockTicks().count()));
            bufferedWriter.write(String.format(Locale.ROOT, "fluid_ticks: %d\n", this.getFluidTicks().count()));
            bufferedWriter.write("distance_manager: " + chunkMap.getDistanceManager().getDebugStatus());
            bufferedWriter.write(String.format(Locale.ROOT, "pending_tasks: %d\n", this.getChunkSource().getPendingTasksCount()));
            if (bufferedWriter != null) {
                bufferedWriter.close();
            }
        }
        catch (final Throwable t) {
            if (bufferedWriter != null) {
                try {
                    bufferedWriter.close();
                }
                catch (final Throwable exception) {
                    t.addSuppressed(exception);
                }
            }
            throw t;
        }
        final CrashReport crashReport = new CrashReport("Level dump", new Exception("dummy"));
        this.fillReportDetails(crashReport);
        try (final Writer bufferedWriter2 = Files.newBufferedWriter(path.resolve("example_crash.txt"), new OpenOption[0])) {
            bufferedWriter2.write(crashReport.getFriendlyReport(ReportType.TEST));
        }
        final Path path2 = path.resolve("chunks.csv");
        try (final Writer bufferedWriter3 = Files.newBufferedWriter(path2, new OpenOption[0])) {}
        final Path path3 = path.resolve("entity_chunks.csv");
        try (final Writer bufferedWriter4 = Files.newBufferedWriter(path3, new OpenOption[0])) {}
        final Path path4 = path.resolve("entities.csv");
        try (final Writer bufferedWriter5 = Files.newBufferedWriter(path4, new OpenOption[0])) {
            dumpEntities(bufferedWriter5, this.getEntities().getAll());
        }
        final Path path5 = path.resolve("block_entities.csv");
        try (final Writer bufferedWriter6 = Files.newBufferedWriter(path5, new OpenOption[0])) {
            this.dumpBlockEntityTickers(bufferedWriter6);
        }
    }
    
    private static void dumpEntities(final Writer writer, final Iterable<Entity> entities) throws IOException {
        final CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("uuid").addColumn("type").addColumn("alive").addColumn("display_name").addColumn("custom_name").build(writer);
        for (final Entity entity : entities) {
            final Component customName = entity.getCustomName();
            final Component displayName = entity.getDisplayName();
            csvOutput.writeRow(entity.getX(), entity.getY(), entity.getZ(), entity.getUUID(), BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()), entity.isAlive(), displayName.getString(), (customName != null) ? customName.getString() : null);
        }
    }
    
    private void dumpBlockEntityTickers(final Writer output) throws IOException {
        final CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("type").build(output);
        for (final TickingBlockEntity tickingBlockEntity : super.blockEntityTickers) {
            final BlockPos pos = tickingBlockEntity.getPos();
            csvOutput.writeRow(pos.getX(), pos.getY(), pos.getZ(), tickingBlockEntity.getType());
        }
    }
    
    @VisibleForTesting
    public void clearBlockEvents(final BoundingBox boundingBox) {
        this.blockEvents.removeIf(blockEventData -> boundingBox.isInside(blockEventData.pos()));
    }
    
    @Override
    public float getShade(final Direction direction, final boolean shade) {
        return 1.0f;
    }
    
    public Iterable<Entity> getAllEntities() {
        return this.getEntities().getAll();
    }
    
    @Override
    public String toString() {
        return "ServerLevel[" + this.serverLevelData.getLevelName();
    }
    
    public boolean isFlat() {
        return this.serverLevelData.isFlatWorld();
    }
    
    @Override
    public long getSeed() {
        return this.serverLevelData.worldGenOptions().seed();
    }
    
    public EndDragonFight getDragonFight() {
        return this.dragonFight;
    }
    
    @Override
    public ServerLevel getLevel() {
        return this;
    }
    
    @Override
    public ServerLevel getMinecraftWorld() {
        return this;
    }
    
    @VisibleForTesting
    public String getWatchdogStats() {
        return String.format(Locale.ROOT, "players: %s, entities: %s [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s", this.players.size(), this.moonrise$getEntityLookup().getDebugInfo(), getTypeCount(this.moonrise$getEntityLookup().getAll(), entity -> BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString()), super.blockEntityTickers.size(), getTypeCount(super.blockEntityTickers, TickingBlockEntity::getType), this.getBlockTicks().count(), this.getFluidTicks().count(), this.gatherChunkSourceStats());
    }
    
    private static <T> String getTypeCount(final Iterable<T> objects, final Function<T, String> typeGetter) {
        try {
            final Object2IntOpenHashMap<String> map = new Object2IntOpenHashMap<String>();
            for (final T object : objects) {
                final String string = typeGetter.apply(object);
                map.addTo(string, 1);
            }
            return map.object2IntEntrySet().stream().sorted(Comparator.comparing((Function<? super Object, ? extends Comparable>)Object2IntMap.Entry::getIntValue).reversed()).limit(5L).map(entry -> (String)entry.getKey() + ":" + entry.getIntValue()).collect((Collector<? super Object, ?, String>)Collectors.joining(","));
        }
        catch (final Exception var6) {
            return "";
        }
    }
    
    @Override
    public LevelEntityGetter<Entity> getEntities() {
        AsyncCatcher.catchOp("Chunk getEntities call");
        return this.moonrise$getEntityLookup();
    }
    
    public void addLegacyChunkEntities(final Stream<Entity> entities) {
        this.addLegacyChunkEntities(entities, null);
    }
    
    public void addLegacyChunkEntities(final Stream<Entity> entities, final ChunkPos chunkPos) {
        this.moonrise$getEntityLookup().addLegacyChunkEntities(entities.toList(), chunkPos);
    }
    
    public void addWorldGenChunkEntities(final Stream<Entity> entities) {
        this.addWorldGenChunkEntities(entities, null);
    }
    
    public void addWorldGenChunkEntities(final Stream<Entity> entities, final ChunkPos chunkPos) {
        this.moonrise$getEntityLookup().addWorldGenChunkEntities(entities.toList(), chunkPos);
    }
    
    public void startTickingChunk(final LevelChunk chunk) {
        chunk.unpackTicks(this.getGameTime());
    }
    
    public void onStructureStartsAvailable(final ChunkAccess chunk) {
        this.server.execute(() -> this.structureCheck.onStructureLoad(chunk.getPos(), chunk.getAllStarts()));
    }
    
    public PathTypeCache getPathTypeCache() {
        return this.pathTypesByPosCache;
    }
    
    public void waitForEntities(final ChunkPos chunkPos, final int radius) {
        final List<ChunkPos> list = ChunkPos.rangeClosed(chunkPos, radius).toList();
        this.chunkSource.mainThreadProcessor.managedBlock(() -> {
            list.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final ChunkPos chunkPos2 = iterator.next();
                if (!this.areEntitiesLoaded(chunkPos2.toLong())) {
                    return false;
                }
            }
            return true;
        });
    }
    
    public boolean isSpawningMonsters() {
        return this.getLevelData().getDifficulty() != Difficulty.PEACEFUL && this.getGameRules().get(GameRules.SPAWN_MOBS) && this.getGameRules().get(GameRules.SPAWN_MONSTERS);
    }
    
    @Override
    public void close() throws IOException {
        super.close();
    }
    
    @Override
    public String gatherChunkSourceStats() {
        return "Chunks[S] W: " + this.chunkSource.gatherStats() + " E: " + this.moonrise$getEntityLookup().getDebugInfo();
    }
    
    public boolean areEntitiesLoaded(final long chunkPos) {
        return this.moonrise$getAnyChunkIfLoaded(CoordinateUtils.getChunkX(chunkPos), CoordinateUtils.getChunkZ(chunkPos)) != null;
    }
    
    public boolean isPositionTickingWithEntitiesLoaded(final long chunkPos) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
        return chunkHolder != null && chunkHolder.isTickingReady();
    }
    
    public boolean isPositionEntityTicking(final BlockPos pos) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(CoordinateUtils.getChunkKey(pos));
        return chunkHolder != null && chunkHolder.isEntityTickingReady();
    }
    
    public boolean areEntitiesActuallyLoadedAndTicking(final ChunkPos chunkPos) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(CoordinateUtils.getChunkKey(chunkPos));
        return chunkHolder != null && chunkHolder.isEntityTickingReady();
    }
    
    public boolean anyPlayerCloseEnoughForSpawning(final BlockPos pos) {
        return this.anyPlayerCloseEnoughForSpawning(new ChunkPos(pos));
    }
    
    public boolean anyPlayerCloseEnoughForSpawning(final ChunkPos chunkPos) {
        return this.chunkSource.chunkMap.anyPlayerCloseEnoughForSpawning(chunkPos);
    }
    
    public boolean canSpreadFireAround(final BlockPos pos) {
        final int i = this.getGameRules().get(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER);
        return i == -1 || this.chunkSource.chunkMap.anyPlayerCloseEnoughTo(pos, i);
    }
    
    public boolean canSpawnEntitiesInChunk(final ChunkPos chunkPos) {
        final NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(CoordinateUtils.getChunkKey(chunkPos));
        return chunkHolder != null && chunkHolder.isEntityTickingReady() && this.getWorldBorder().isWithinBounds(chunkPos);
    }
    
    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.server.getWorldData().enabledFeatures();
    }
    
    @Override
    public PotionBrewing potionBrewing() {
        return this.server.potionBrewing();
    }
    
    @Override
    public FuelValues fuelValues() {
        return this.server.fuelValues();
    }
    
    public RandomSource getRandomSequence(final Identifier location) {
        return this.randomSequences.get(location, this.getSeed());
    }
    
    public RandomSequences getRandomSequences() {
        return this.randomSequences;
    }
    
    public GameRules getGameRules() {
        return this.cachedGameRules;
    }
    
    public List<ServerPlayer> getPlayersForGlobalSoundGamerule() {
        return this.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) ? this.getServer().getPlayerList().players : this.players();
    }
    
    public double getGlobalSoundRangeSquared(final Function<SpigotWorldConfig, Integer> rangeFunction) {
        final double range = rangeFunction.apply(super.spigotConfig);
        return (range <= 0.0) ? 4096.0 : (range * range);
    }
    
    @Deprecated
    public void checkCapturedTreeStateForObserverNotify(final BlockPos pos, final CraftBlockState craftBlockState) {
        if (craftBlockState.getPosition().getY() == pos.getY() && this.getBlockState(craftBlockState.getPosition()) == craftBlockState.getHandle()) {
            this.notifyAndUpdatePhysics(craftBlockState.getPosition(), null, craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getFlags(), 512);
        }
    }
    
    @Override
    public CrashReportCategory fillReportDetails(final CrashReport report) {
        final CrashReportCategory crashReportCategory = super.fillReportDetails(report);
        crashReportCategory.setDetail("Loaded entity count", () -> String.valueOf(this.moonrise$getEntityLookup().getEntityCount()));
        return crashReportCategory;
    }
    
    @Override
    public int getSeaLevel() {
        return this.chunkSource.getGenerator().getSeaLevel();
    }
    
    @Override
    public void onBlockEntityAdded(final BlockEntity entity) {
        super.onBlockEntityAdded(entity);
        this.debugSynchronizers.registerBlockEntity(entity);
    }
    
    public LevelDebugSynchronizers debugSynchronizers() {
        return this.debugSynchronizers;
    }
    
    @Override
    public WireHandler getWireHandler() {
        return this.wireHandler;
    }
    
    public boolean isAllowedToEnterPortal(final Level level) {
        return level.dimension() != Level.NETHER || this.getGameRules().get(GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS);
    }
    
    public boolean isPvpAllowed() {
        return this.getGameRules().get(GameRules.PVP);
    }
    
    public boolean isCommandBlockEnabled() {
        return this.getGameRules().get(GameRules.COMMAND_BLOCKS_WORK);
    }
    
    public boolean isSpawnerBlockEnabled() {
        return this.getGameRules().get(GameRules.SPAWNER_BLOCKS_WORK);
    }
    
    @Override
    public Player getGlobalPlayerByUUID(final UUID uuid) {
        return this.server.getPlayerList().getPlayer(uuid);
    }
    
    public long getLagCompensationTick() {
        return this.lagCompensationTick;
    }
    
    public void updateLagCompensationTick() {
        this.lagCompensationTick = (System.nanoTime() - MinecraftServer.SERVER_INIT) / ServerLevel.LAG_COMPENSATION_TICK_INTERVAL;
    }
    
    public GlobalTemptationLookup getTemptGoalLookup() {
        return this.globalTemptationLookup;
    }
    
    static {
        END_SPAWN_POINT = new BlockPos(100, 50, 0);
        RAIN_DELAY = UniformInt.of(12000, 180000);
        RAIN_DURATION = UniformInt.of(12000, 24000);
        THUNDER_DELAY = UniformInt.of(12000, 180000);
        THUNDER_DURATION = UniformInt.of(3600, 15600);
        LOGGER = LogUtils.getLogger();
        EMPTY_LEVEL_CHUNKS = new LevelChunk[0];
        LAG_COMPENSATION_TICK_INTERVAL = TimeUnit.MILLISECONDS.toNanos(50L);
    }
    
    final class EntityCallbacks implements LevelCallback<Entity>
    {
        @Override
        public void onCreated(final Entity entity) {
            if (ServerLevel.this.isLocatorBarEnabled && entity instanceof WaypointTransmitter) {
                final WaypointTransmitter waypointTransmitter = (WaypointTransmitter)entity;
                if (waypointTransmitter.isTransmittingWaypoint()) {
                    ServerLevel.this.getWaypointManager().trackWaypoint(waypointTransmitter);
                }
            }
            entity.setOldPosAndRot();
        }
        
        @Override
        public void onDestroyed(final Entity entity) {
            if (entity instanceof final WaypointTransmitter waypointTransmitter) {
                ServerLevel.this.getWaypointManager().untrackWaypoint(waypointTransmitter);
            }
            ServerLevel.this.getScoreboard().entityRemoved(entity);
        }
        
        @Override
        public void onTickingStart(final Entity entity) {
            if (entity instanceof Marker && !ServerLevel.this.tickMarkers) {
                return;
            }
            ServerLevel.this.entityTickList.add(entity);
        }
        
        @Override
        public void onTickingEnd(final Entity entity) {
            ServerLevel.this.entityTickList.remove(entity);
            if (ServerLevel.this.paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && ServerLevel.this.paperConfig().misc.legacyEnderPearlBehavior && entity instanceof ThrownEnderpearl) {
                final ThrownEnderpearl pearl = (ThrownEnderpearl)entity;
                pearl.setOwner((Entity)null);
            }
        }
        
        @Override
        public void onTrackingStart(final Entity entity) {
            AsyncCatcher.catchOp("entity register");
            if (entity instanceof final ServerPlayer serverPlayer) {
                ServerLevel.this.players.add(serverPlayer);
                if (ServerLevel.this.isLocatorBarEnabled && serverPlayer.isReceivingWaypoints()) {
                    ServerLevel.this.getWaypointManager().addPlayer(serverPlayer);
                }
                ServerLevel.this.updateSleepingPlayerList();
            }
            if (ServerLevel.this.isLocatorBarEnabled && entity instanceof WaypointTransmitter) {
                final WaypointTransmitter waypointTransmitter = (WaypointTransmitter)entity;
                if (waypointTransmitter.isTransmittingWaypoint()) {
                    ServerLevel.this.getWaypointManager().trackWaypoint(waypointTransmitter);
                }
            }
            if (entity instanceof final Mob mob) {
                ServerLevel.this.navigatingMobs.add(mob);
            }
            if (entity instanceof final EnderDragon enderDragon) {
                for (final EnderDragonPart enderDragonPart : enderDragon.getSubEntities()) {
                    ServerLevel.this.dragonParts.put(enderDragonPart.getId(), enderDragonPart);
                }
            }
            entity.updateDynamicGameEventListener(DynamicGameEventListener::add);
            entity.inWorld = true;
            entity.valid = true;
            ServerLevel.this.getChunkSource().addEntity(entity);
            if (entity.origin == null) {
                entity.origin = entity.position();
            }
            if (entity.originWorld == null) {
                entity.originWorld = ServerLevel.this.getWorld().getUID();
            }
            new EntityAddToWorldEvent(entity.getBukkitEntity(), ServerLevel.this.getWorld()).callEvent();
        }
        
        @Override
        public void onTrackingEnd(final Entity entity) {
            AsyncCatcher.catchOp("entity unregister");
            if (entity instanceof final Player player) {
                for (final ServerLevel level : ServerLevel.this.getServer().levelsArray) {
                    for (final Optional<SavedData> savedData : level.getDataStorage().cache.values()) {
                        if (!savedData.isEmpty()) {
                            final MapItemSavedData value = savedData.get();
                            if (!(value instanceof MapItemSavedData)) {
                                continue;
                            }
                            final MapItemSavedData map = value;
                            synchronized (map) {
                                map.carriedByPlayers.remove(player);
                                if (!map.carriedBy.removeIf(holdingPlayer -> holdingPlayer.player == player)) {
                                    continue;
                                }
                                map.decorations.remove(player.getName().getString());
                            }
                        }
                    }
                }
            }
            if (entity.getBukkitEntity() instanceof InventoryHolder && (!(entity instanceof ServerPlayer) || entity.getRemovalReason() != Entity.RemovalReason.KILLED)) {
                final CraftEntity bukkitEntity = entity.getBukkitEntity();
                if (bukkitEntity instanceof final Merchant merchant) {
                    if (merchant.getTrader() != null) {
                        merchant.getTrader().closeInventory(InventoryCloseEvent.Reason.UNLOADED);
                    }
                }
                for (final HumanEntity h : Lists.newArrayList((Iterable<? extends HumanEntity>)((InventoryHolder)entity.getBukkitEntity()).getInventory().getViewers())) {
                    if (h != null) {
                        h.closeInventory(InventoryCloseEvent.Reason.UNLOADED);
                    }
                }
            }
            ServerLevel.this.getChunkSource().removeEntity(entity);
            if (entity instanceof final ServerPlayer serverPlayer) {
                ServerLevel.this.players.remove(serverPlayer);
                ServerLevel.this.getWaypointManager().removePlayer(serverPlayer);
                ServerLevel.this.updateSleepingPlayerList();
            }
            if (entity instanceof final Mob mob) {
                ServerLevel.this.navigatingMobs.remove(mob);
            }
            if (entity instanceof final EnderDragon enderDragon) {
                for (final EnderDragonPart enderDragonPart : enderDragon.getSubEntities()) {
                    ServerLevel.this.dragonParts.remove(enderDragonPart.getId());
                }
            }
            entity.updateDynamicGameEventListener(DynamicGameEventListener::remove);
            ServerLevel.this.debugSynchronizers.dropEntity(entity);
            entity.valid = false;
            if (!(entity instanceof ServerPlayer)) {
                for (final ServerPlayer player2 : ServerLevel.this.server.getPlayerList().players) {
                    player2.getBukkitEntity().onEntityRemove(entity);
                }
            }
            new EntityRemoveFromWorldEvent(entity.getBukkitEntity(), ServerLevel.this.getWorld()).callEvent();
        }
        
        @Override
        public void onSectionChange(final Entity entity) {
            entity.updateDynamicGameEventListener(DynamicGameEventListener::move);
        }
    }
}
