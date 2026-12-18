// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.minecraft.util.profiling.ResultField;
import java.util.UUID;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import java.util.concurrent.CompletionStage;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.CrashReportCategory;
import java.nio.file.FileStore;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ChatType;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.server.level.DemoMode;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.TextFilter;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.metrics.MetricsSamplerProvider;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import java.util.function.LongSupplier;
import net.minecraft.util.profiling.metrics.profiling.ServerMetricsSamplersProvider;
import net.minecraft.util.NativeModuleLister;
import java.lang.management.ThreadMXBean;
import java.util.Comparator;
import java.lang.management.ThreadInfo;
import java.lang.management.ManagementFactory;
import com.google.common.base.Splitter;
import java.io.File;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import java.io.Writer;
import java.util.Arrays;
import java.nio.file.OpenOption;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.players.UserWhiteList;
import org.bukkit.event.player.PlayerKickEvent;
import net.minecraft.server.packs.repository.PackSource;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.world.level.DataPackConfig;
import com.google.common.collect.Sets;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import java.util.stream.Stream;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.world.level.WorldDataConfiguration;
import io.papermc.paper.command.brigadier.PaperBrigadier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.TagLoader;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import java.util.function.Predicate;
import io.papermc.paper.annotation.DoNotUse;
import io.papermc.paper.event.server.ServerResourcesReloadedEvent;
import java.util.concurrent.CompletableFuture;
import io.papermc.paper.util.ServerStopRejectedExecutionException;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import io.papermc.paper.event.world.WorldDifficultyChangeEvent;
import org.bukkit.craftbukkit.util.CraftDifficulty;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.util.CryptException;
import net.minecraft.util.Crypt;
import net.minecraft.util.ModCheck;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.SystemReport;
import net.minecraft.obfuscate.DontObfuscate;
import io.papermc.paper.ServerBuildInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.gametest.framework.GameTestTicker;
import io.papermc.paper.adventure.providers.ClickCallbackProviderImpl;
import org.bukkit.Bukkit;
import io.papermc.paper.threadedregions.scheduler.FoliaGlobalRegionScheduler;
import net.minecraft.server.level.ServerPlayer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.TimeUtil;
import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import net.minecraft.util.PngInfo;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.function.BooleanSupplier;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.ReportType;
import java.util.Locale;
import org.bukkit.craftbukkit.Main;
import io.papermc.paper.threadedregions.RegionizedServerInitEvent;
import java.util.concurrent.locks.LockSupport;
import io.papermc.paper.log.CustomLogManager;
import net.minecrell.terminalconsole.TerminalConsoleAppender;
import ca.spottedleaf.moonrise.common.util.MoonriseCommon;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import org.spigotmc.SpigotConfig;
import io.papermc.paper.util.MCUtil;
import net.minecraft.commands.Commands;
import org.spigotmc.WatchdogThread;
import io.papermc.paper.util.TraceUtil;
import net.minecraft.util.ProgressListener;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import org.bukkit.event.world.WorldLoadEvent;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.server.level.ChunkLoadCounter;
import net.minecraft.world.Difficulty;
import org.bukkit.Location;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.server.level.PlayerSpawnFinder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.LevelHeightAccessor;
import org.bukkit.craftbukkit.util.CraftLocation;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.SharedConstants;
import java.util.Optional;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.core.GlobalPos;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import org.bukkit.event.world.WorldInitEvent;
import org.bukkit.generator.BlockPopulator;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.bukkit.generator.WorldInfo;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldOptions;
import java.util.Collections;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.scores.Scoreboard;
import org.bukkit.craftbukkit.scoreboard.CraftScoreboardManager;
import net.minecraft.world.scores.ScoreboardSaveData;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.RandomSequences;
import org.bukkit.craftbukkit.generator.CraftWorldInfo;
import net.minecraft.world.level.dimension.DimensionType;
import org.bukkit.World;
import net.minecraft.world.level.CustomSpawner;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.dimension.LevelStem;
import org.bukkit.event.Event;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.craftbukkit.help.SimpleHelpMap;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.command.brigadier.PaperCommands;
import io.papermc.paper.plugin.PluginInitializerManager;
import org.bukkit.Server;
import org.bukkit.plugin.PluginLoadOrder;
import org.apache.commons.lang3.StringUtils;
import java.util.concurrent.ThreadLocalRandom;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.scores.PlayerTeam;
import java.util.Collection;
import io.papermc.paper.world.PaperWorldLoader;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import java.io.IOException;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderGetter;
import com.universeprojects.ticklimiter.manager.TLManager;
import org.bukkit.craftbukkit.util.ServerShutdownThread;
import io.papermc.paper.util.LogManagerShutdownThread;
import com.mojang.jtracy.TracyClient;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import io.papermc.paper.adventure.ImprovedChatDecorator;
import java.util.concurrent.Executors;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.universeprojects.util.thread.Threads;
import java.util.concurrent.TimeUnit;
import com.universeprojects.util.thread.world.ticker.impl.WorldTicker;
import com.universeprojects.util.thread.world.ticker.impl.AsyncWorldTicker;
import java.util.HashSet;
import java.util.concurrent.ConcurrentLinkedQueue;
import com.universeprojects.util.NOOPServerDebugSubscribers;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.Util;
import com.google.common.collect.Maps;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import com.google.common.collect.Lists;
import net.minecraft.server.level.progress.LevelLoadListener;
import java.util.Iterator;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.function.Function;
import ca.spottedleaf.moonrise.common.time.TickTime;
import net.minecraft.network.chat.ChatDecorator;
import java.util.concurrent.ExecutorService;
import io.papermc.paper.threadedregions.EntityScheduler;
import ca.spottedleaf.moonrise.common.time.Schedule;
import ca.spottedleaf.moonrise.common.time.TickData;
import com.universeprojects.util.thread.world.ticker.IWorldTicker;
import java.util.Set;
import io.papermc.paper.configuration.WorldConfigsCache;
import io.papermc.paper.configuration.PaperConfigurations;
import java.util.Queue;
import org.bukkit.command.ConsoleCommandSender;
import joptsimple.OptionSet;
import org.bukkit.craftbukkit.CraftServer;
import net.minecraft.network.PacketProcessor;
import com.mojang.jtracy.DiscontinuousFrame;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.util.debug.ServerDebugSubscribers;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import java.util.concurrent.Executor;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.world.level.storage.CommandStorage;
import net.minecraft.world.Stopwatches;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.notifications.ServerActivityMonitor;
import net.minecraft.server.notifications.NotificationManager;
import com.mojang.authlib.GameProfile;
import java.security.KeyPair;
import net.kyori.adventure.text.Component;
import java.net.Proxy;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.core.LayeredRegistryAccess;
import com.mojang.datafixers.DataFixer;
import net.minecraft.util.RandomSource;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.network.ServerConnectionListener;
import java.nio.file.Path;
import net.minecraft.util.profiling.ProfileResults;
import java.util.function.Consumer;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import java.util.List;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.level.LevelSettings;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.commands.CommandSource;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;

public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements ServerInfo, CommandSource, ChunkIOErrorReporter, ChunkSystemMinecraftServer
{
    private static MinecraftServer SERVER;
    public static final Logger LOGGER;
    public static final ComponentLogger COMPONENT_LOGGER;
    public static final String VANILLA_BRAND = "vanilla";
    private static final float AVERAGE_TICK_TIME_SMOOTHING = 0.8f;
    private static final int TICK_STATS_SPAN = 100;
    private static final long OVERLOADED_THRESHOLD_NANOS;
    private static final int OVERLOADED_TICKS_THRESHOLD = 20;
    private static final long OVERLOADED_WARNING_INTERVAL_NANOS;
    private static final int OVERLOADED_TICKS_WARNING_INTERVAL = 100;
    private static final long STATUS_EXPIRE_TIME_NANOS;
    private static final long PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
    private static final int MAX_STATUS_PLAYER_SAMPLE = 12;
    public static final int SPAWN_POSITION_SEARCH_RADIUS = 5;
    private static final int SERVER_ACTIVITY_MONITOR_SECONDS_BETWEEN_NOTIFICATIONS = 30;
    private static final int AUTOSAVE_INTERVAL = 6000;
    private static final int MIMINUM_AUTOSAVE_TICKS = 100;
    private static final int MAX_TICK_LATENCY = 3;
    public static final int ABSOLUTE_MAX_WORLD_SIZE = 29999984;
    public static final LevelSettings DEMO_SETTINGS;
    public static final NameAndId ANONYMOUS_PLAYER_PROFILE;
    public LevelStorageSource.LevelStorageAccess storageSource;
    public final PlayerDataStorage playerDataStorage;
    private final List<Runnable> tickables;
    private MetricsRecorder metricsRecorder;
    private Consumer<ProfileResults> onMetricsRecordingStopped;
    private Consumer<Path> onMetricsRecordingFinished;
    private boolean willStartRecordingMetrics;
    private TimeProfiler debugCommandProfiler;
    private boolean debugCommandProfilerDelayStart;
    private ServerConnectionListener connection;
    private ServerStatus status;
    private ServerStatus.Favicon statusIcon;
    private final RandomSource random;
    public final DataFixer fixerUpper;
    private String localIp;
    private int port;
    private final LayeredRegistryAccess<RegistryLayer> registries;
    private Map<ResourceKey<Level>, ServerLevel> levels;
    public ServerLevel[] levelsArray;
    private PlayerList playerList;
    private volatile boolean running;
    private volatile boolean isRestarting;
    private boolean stopped;
    private int tickCount;
    private int ticksUntilAutosave;
    protected final Proxy proxy;
    private boolean onlineMode;
    private boolean preventProxyConnections;
    private Component motd;
    private int playerIdleTimeout;
    private final long[] tickTimesNanos;
    private long aggregatedTickTimesNanos;
    private KeyPair keyPair;
    private GameProfile singleplayerProfile;
    private boolean isDemo;
    private volatile boolean isReady;
    private long lastOverloadWarningNanos;
    protected final Services services;
    private final NotificationManager notificationManager;
    private final ServerActivityMonitor serverActivityMonitor;
    private long lastServerStatus;
    public final Thread serverThread;
    private long lastTickNanos;
    private long taskExecutionStartNanos;
    private long idleTimeNanos;
    private long nextTickTimeNanos;
    private boolean waitingForNextTick;
    private long delayedTasksMaxNextTickTimeNanos;
    private boolean mayHaveDelayedTasks;
    private final PackRepository packRepository;
    private final ServerScoreboard scoreboard;
    private Stopwatches stopwatches;
    private CommandStorage commandStorage;
    private final CustomBossEvents customBossEvents;
    private final ServerFunctionManager functionManager;
    private boolean enforceWhitelist;
    private boolean usingWhitelist;
    private float smoothedTickTimeMillis;
    public final Executor executor;
    private String serverId;
    public ReloadableResources resources;
    private final StructureTemplateManager structureTemplateManager;
    private final ServerTickRateManager tickRateManager;
    private final ServerDebugSubscribers debugSubscribers;
    protected WorldData worldData;
    private LevelData.RespawnData effectiveRespawnData;
    public PotionBrewing potionBrewing;
    private FuelValues fuelValues;
    private int emptyTicks;
    private volatile boolean isSaving;
    private static final AtomicReference<RuntimeException> fatalException;
    private final SuppressedExceptionCollector suppressedExceptions;
    private final DiscontinuousFrame tickFrame;
    private final PacketProcessor packetProcessor;
    public final WorldLoader.DataLoadContext worldLoaderContext;
    public CraftServer server;
    public OptionSet options;
    public ConsoleCommandSender console;
    public static int currentTick;
    public Queue<Runnable> processQueue;
    public int autosavePeriod;
    public boolean forceTicks;
    public static final int TPS = 20;
    public static final int TICK_TIME = 50000000;
    public volatile boolean hasFullyShutdown;
    public volatile boolean abnormalExit;
    public volatile Thread shutdownThread;
    public final PaperConfigurations paperConfigurations;
    public final WorldConfigsCache worldConfigs;
    public boolean isIteratingOverLevels;
    private final Set<String> pluginsBlockingSleep;
    public static final long SERVER_INIT;
    private final IWorldTicker worldTicker;
    public final TickData tickTimes1s;
    public final TickData tickTimes5s;
    public final TickData tickTimes10s;
    public final TickData tickTimes15s;
    public final TickData tickTimes1m;
    public final TickData tickTimes5m;
    public final TickData tickTimes15m;
    private final Schedule tickSchedule;
    private long lastTickStart;
    private long currentTickStart;
    private long scheduledTickStart;
    private long taskExecutionTime;
    private final Object statsLock;
    private double[] tps;
    private TickData.MSPTData msptData5s;
    private volatile Throwable chunkSystemCrash;
    private static final long CHUNK_TASK_QUEUE_BACKOFF_MIN_TIME = 25000L;
    private static final long MAX_CHUNK_EXEC_TIME = 1000L;
    private static final long TASK_EXECUTION_FAILURE_BACKOFF = 5000L;
    private long lastMidTickExecute;
    private long lastMidTickExecuteFailure;
    private boolean hasStopped;
    private boolean hasLoggedStop;
    private final Object stopLock;
    public final EntityScheduler.EntitySchedulerTickList entitySchedulerTickList;
    public final ExecutorService chatExecutor;
    public final ChatDecorator improvedChatDecorator;
    
    private void addTickTime(final TickTime time) {
        synchronized (this.statsLock) {
            this.tickTimes1s.addDataFrom(time);
            this.tickTimes5s.addDataFrom(time);
            this.tickTimes10s.addDataFrom(time);
            this.tickTimes15s.addDataFrom(time);
            this.tickTimes1m.addDataFrom(time);
            this.tickTimes5m.addDataFrom(time);
            this.tickTimes15m.addDataFrom(time);
            this.clearTickTimeStatistics();
        }
    }
    
    private void clearTickTimeStatistics() {
        this.msptData5s = null;
        this.tps = null;
    }
    
    private static double getTPS(final TickData tickData, final long tickInterval) {
        final Double avg = tickData.getTPSAverage(null, tickInterval);
        if (avg == null) {
            return 1.0E9 / tickInterval;
        }
        return avg;
    }
    
    public double[] getTPS() {
        synchronized (this.statsLock) {
            double[] tps = this.tps;
            if (tps == null) {
                tps = this.computeTPS();
                this.tps = tps;
            }
            return tps.clone();
        }
    }
    
    public TickData.MSPTData getMSPTData5s() {
        synchronized (this.statsLock) {
            if (this.msptData5s == null) {
                this.msptData5s = this.tickTimes5s.getMSPTData(null, this.tickRateManager().nanosecondsPerTick());
            }
            return this.msptData5s;
        }
    }
    
    public double[] computeTPS() {
        final long interval = this.tickRateManager().nanosecondsPerTick();
        return new double[] { getTPS(this.tickTimes1m, interval), getTPS(this.tickTimes5m, interval), getTPS(this.tickTimes15m, interval) };
    }
    
    public static <S extends MinecraftServer> S spin(final Function<Thread, S> threadFunction) {
        MCTypeRegistry.init();
        final AtomicReference<S> atomicReference = new AtomicReference<S>();
        final Thread thread = new TickThread(() -> atomicReference.get().runServer(), "Server thread");
        thread.setUncaughtExceptionHandler((thread1, exception) -> MinecraftServer.LOGGER.error("Uncaught exception in server thread", exception));
        thread.setPriority(7);
        if (Runtime.getRuntime().availableProcessors() > 4) {
            thread.setPriority(8);
        }
        final S minecraftServer = threadFunction.apply(thread);
        atomicReference.set(minecraftServer);
        thread.start();
        return minecraftServer;
    }
    
    @Override
    public final void moonrise$setChunkSystemCrash(final Throwable throwable) {
        this.chunkSystemCrash = throwable;
    }
    
    private boolean tickMidTickTasks() {
        boolean executed = false;
        for (final ServerLevel world : this.levelsArray) {
            final long currTime = System.nanoTime();
            if (currTime - world.moonrise$getLastMidTickFailure() > 5000L) {
                if (!world.getChunkSource().pollTask()) {
                    world.moonrise$setLastMidTickFailure(currTime);
                }
                else {
                    executed = true;
                }
            }
        }
        return executed;
    }
    
    @Override
    public final void moonrise$executeMidTickTasks() {
        final long startTime = System.nanoTime();
        if (startTime - this.lastMidTickExecute <= 25000L || startTime - this.lastMidTickExecuteFailure <= 5000L) {
            return;
        }
        boolean moreTasks;
        long currTime;
        long diff;
        do {
            moreTasks = this.tickMidTickTasks();
            currTime = System.nanoTime();
            diff = currTime - startTime;
        } while (moreTasks && diff < 1000L);
        if (!moreTasks) {
            this.lastMidTickExecuteFailure = currTime;
        }
        long overuse = diff - 1000L;
        if (overuse >= 10000000L) {
            overuse = 10000000L;
        }
        final double overuseCount = overuse / 1000.0;
        final long extraSleep = Math.round(overuseCount * 25000.0);
        this.lastMidTickExecute = currTime + extraSleep;
    }
    
    @Override
    public final void moonrise$issueEmergencySave() {
        MinecraftServer.LOGGER.warn("Performing emergency save...");
        MinecraftServer.LOGGER.info("Saving all players...");
        this.getPlayerList().saveAll();
        MinecraftServer.LOGGER.info("Saved all players");
        MinecraftServer.LOGGER.info("Saving all worlds...");
        for (ServerLevel world : this.getAllLevels()) {
            MinecraftServer.LOGGER.info("Saving chunks in world '" + WorldUtil.getWorldName(world) + "'...");
            world.moonrise$issueEmergencySave();
            MinecraftServer.LOGGER.info("Saved chunks in world '" + WorldUtil.getWorldName(world) + "'...");
        }
        MinecraftServer.LOGGER.info("Saved all worlds");
        MinecraftServer.LOGGER.warn("Performed emergency save");
    }
    
    public MinecraftServer(final OptionSet options, final WorldLoader.DataLoadContext worldLoaderContext, final Thread serverThread, final LevelStorageSource.LevelStorageAccess storageSource, final PackRepository packRepository, final WorldStem worldStem, final Proxy proxy, final DataFixer fixerUpper, final Services services, final LevelLoadListener levelLoadListener) {
        super("Server");
        this.tickables = (List<Runnable>)Lists.newArrayList();
        this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
        this.onMetricsRecordingStopped = (results -> this.stopRecordingMetrics());
        this.onMetricsRecordingFinished = (path -> {});
        this.random = RandomSource.create();
        this.port = -1;
        this.levels = (Map<ResourceKey<Level>, ServerLevel>)Maps.newLinkedHashMap();
        this.levelsArray = new ServerLevel[0];
        this.running = true;
        this.isRestarting = false;
        this.ticksUntilAutosave = 6000;
        this.tickTimesNanos = new long[100];
        this.aggregatedTickTimesNanos = 0L;
        this.lastTickNanos = Util.getNanos();
        this.taskExecutionStartNanos = Util.getNanos();
        this.nextTickTimeNanos = Util.getNanos();
        this.waitingForNextTick = false;
        this.scoreboard = new ServerScoreboard(this);
        this.customBossEvents = new CustomBossEvents();
        this.debugSubscribers = (UniverseConfig.disableServerDebug ? new NOOPServerDebugSubscribers(this) : new ServerDebugSubscribers(this));
        this.effectiveRespawnData = LevelData.RespawnData.DEFAULT;
        this.suppressedExceptions = new SuppressedExceptionCollector();
        this.processQueue = new ConcurrentLinkedQueue<Runnable>();
        this.isIteratingOverLevels = false;
        this.pluginsBlockingSleep = new HashSet<String>();
        this.worldTicker = (UniverseConfig.enableParallelWorldTicking ? new AsyncWorldTicker() : new WorldTicker());
        this.tickTimes1s = new TickData(TimeUnit.SECONDS.toNanos(1L));
        this.tickTimes5s = new TickData(TimeUnit.SECONDS.toNanos(5L));
        this.tickTimes10s = new TickData(TimeUnit.SECONDS.toNanos(10L));
        this.tickTimes15s = new TickData(TimeUnit.SECONDS.toNanos(15L));
        this.tickTimes1m = new TickData(TimeUnit.MINUTES.toNanos(1L));
        this.tickTimes5m = new TickData(TimeUnit.MINUTES.toNanos(5L));
        this.tickTimes15m = new TickData(TimeUnit.MINUTES.toNanos(15L));
        this.tickSchedule = new Schedule(0L);
        this.statsLock = new Object();
        this.hasStopped = false;
        this.hasLoggedStop = false;
        this.stopLock = new Object();
        this.entitySchedulerTickList = new EntityScheduler.EntitySchedulerTickList();
        this.chatExecutor = (UniverseConfig.enableChatSchedulerVirtualThreads ? Threads.CHAT_EXECUTOR : Executors.newCachedThreadPool(new ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Chat Thread - #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build()));
        this.improvedChatDecorator = new ImprovedChatDecorator(this);
        MinecraftServer.SERVER = this;
        this.registries = worldStem.registries();
        this.worldData = worldStem.worldData();
        this.proxy = proxy;
        this.packRepository = packRepository;
        this.resources = new ReloadableResources(worldStem.resourceManager(), worldStem.dataPackResources());
        this.services = services;
        this.tickRateManager = new ServerTickRateManager(this);
        this.storageSource = storageSource;
        this.playerDataStorage = storageSource.createPlayerStorage();
        this.fixerUpper = fixerUpper;
        this.functionManager = new ServerFunctionManager(this, this.resources.managers.getFunctionLibrary());
        final HolderGetter<Block> holderGetter = (HolderGetter<Block>)this.registries.compositeAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BLOCK).filterFeatures(this.worldData.enabledFeatures());
        this.structureTemplateManager = new StructureTemplateManager(worldStem.resourceManager(), storageSource, fixerUpper, holderGetter);
        this.serverThread = serverThread;
        this.executor = Util.backgroundExecutor();
        this.potionBrewing = PotionBrewing.bootstrap(this.worldData.enabledFeatures());
        this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
        this.fuelValues = FuelValues.vanillaBurnTimes(this.registries.compositeAccess(), this.worldData.enabledFeatures());
        this.tickFrame = TracyClient.createDiscontinuousFrame("Server Tick");
        this.notificationManager = new NotificationManager();
        this.serverActivityMonitor = new ServerActivityMonitor(this.notificationManager, 30);
        this.packetProcessor = new PacketProcessor(serverThread);
        this.options = options;
        this.worldLoaderContext = worldLoaderContext;
        Threads.init();
        LogManagerShutdownThread.unhook();
        Runtime.getRuntime().addShutdownHook(new ServerShutdownThread(this));
        this.paperConfigurations = services.paper().configurations();
        this.worldConfigs = new WorldConfigsCache();
        TLManager.tick();
    }
    
    protected abstract boolean initServer() throws IOException;
    
    public ChunkLoadStatusView createChunkLoadStatusView(final int radius) {
        return new ChunkLoadStatusView() {
            private ChunkMap chunkMap;
            private int centerChunkX;
            private int centerChunkZ;
            
            @Override
            public void moveTo(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
                final ServerLevel level = MinecraftServer.this.getLevel(dimension);
                this.chunkMap = ((level != null) ? level.getChunkSource().chunkMap : null);
                this.centerChunkX = chunkPos.x;
                this.centerChunkZ = chunkPos.z;
            }
            
            @Override
            public ChunkStatus get(final int x, final int z) {
                return (this.chunkMap == null) ? null : this.chunkMap.getLatestStatus(ChunkPos.asLong(x + this.centerChunkX - radius, z + this.centerChunkZ - radius));
            }
            
            @Override
            public int radius() {
                return radius;
            }
        };
    }
    
    protected void loadLevel(final String levelId) {
        final PaperWorldLoader loader = PaperWorldLoader.create(this, levelId);
        loader.loadInitialWorlds();
    }
    
    protected void initPostWorld() {
        final ServerScoreboard scoreboard = this.getScoreboard();
        final Collection<String> toRemove = scoreboard.getPlayerTeams().stream().filter(team -> team.getName().startsWith("collideRule_")).map((Function<? super PlayerTeam, ?>)PlayerTeam::getName).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
        for (final String teamName : toRemove) {
            scoreboard.removePlayerTeam(scoreboard.getPlayerTeam(teamName));
        }
        if (!GlobalConfiguration.get().collisions.enablePlayerCollisions) {
            this.getPlayerList().collideRuleTeamName = StringUtils.left("collideRule_" + ThreadLocalRandom.current().nextInt(), 16);
            final PlayerTeam collideTeam = scoreboard.addPlayerTeam(this.getPlayerList().collideRuleTeamName);
            collideTeam.setSeeFriendlyInvisibles(false);
        }
        this.server.enablePlugins(PluginLoadOrder.POSTWORLD);
        this.server.spark.registerCommandBeforePlugins(this.server);
        this.server.spark.enableAfterPlugins(this.server);
        if (PluginInitializerManager.instance().pluginRemapper != null) {
            PluginInitializerManager.instance().pluginRemapper.pluginsEnabled();
        }
        PaperCommands.INSTANCE.setValid();
        LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent((LifecycleEventType<LifecycleEventOwner, ? extends ReloadableRegistrarEvent<? super PaperCommands>, ?>)LifecycleEvents.COMMANDS, PaperCommands.INSTANCE, Plugin.class, ReloadableRegistrarEvent.Cause.INITIAL);
        this.server.getCommandMap().registerServerAliases();
        ((SimpleHelpMap)this.server.getHelpMap()).initializeCommands();
        this.server.getPluginManager().callEvent(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));
        this.connection.acceptConnections();
    }
    
    protected void forceDifficulty() {
    }
    
    public void createLevel(final LevelStem levelStem, final PaperWorldLoader.WorldLoadingInfo loadingInfo, final LevelStorageSource.LevelStorageAccess levelStorageAccess, final PrimaryLevelData serverLevelData) {
        final WorldOptions worldOptions = serverLevelData.worldGenOptions();
        final long seed = worldOptions.seed();
        final long l = BiomeManager.obfuscateSeed(seed);
        final List<CustomSpawner> list = ImmutableList.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(serverLevelData));
        final ChunkGenerator chunkGenerator = this.server.getGenerator(loadingInfo.name());
        BiomeProvider biomeProvider = this.server.getBiomeProvider(loadingInfo.name());
        final WorldInfo worldInfo = new CraftWorldInfo(serverLevelData, levelStorageAccess, World.Environment.getEnvironment(loadingInfo.dimension()), levelStem.type().value(), levelStem.generator(), this.registryAccess());
        if (biomeProvider == null && chunkGenerator != null) {
            biomeProvider = chunkGenerator.getDefaultBiomeProvider(worldInfo);
        }
        final ResourceKey<Level> dimensionKey = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, loadingInfo.stemKey().identifier());
        ServerLevel serverLevel;
        if (loadingInfo.stemKey() == LevelStem.OVERWORLD) {
            serverLevel = new ServerLevel(this, this.executor, levelStorageAccess, serverLevelData, dimensionKey, levelStem, serverLevelData.isDebugWorld(), l, list, true, null, World.Environment.getEnvironment(loadingInfo.dimension()), chunkGenerator, biomeProvider);
            (this.worldData = serverLevelData).setGameType(((DedicatedServer)this).getProperties().gameMode.get());
            final DimensionDataStorage dataStorage = serverLevel.getDataStorage();
            this.scoreboard.load(dataStorage.computeIfAbsent(ScoreboardSaveData.TYPE).getData());
            this.commandStorage = new CommandStorage(dataStorage);
            this.stopwatches = dataStorage.computeIfAbsent(Stopwatches.TYPE);
            this.server.scoreboardManager = new CraftScoreboardManager(this, serverLevel.getScoreboard());
        }
        else {
            List<CustomSpawner> spawners;
            if (GlobalConfiguration.get().misc.useDimensionTypeForCustomSpawners && levelStem.type().is(BuiltinDimensionTypes.OVERWORLD)) {
                spawners = list;
            }
            else {
                spawners = Collections.emptyList();
            }
            serverLevel = new ServerLevel(this, this.executor, levelStorageAccess, serverLevelData, dimensionKey, levelStem, this.worldData.isDebugWorld(), l, spawners, true, this.overworld().getRandomSequences(), World.Environment.getEnvironment(loadingInfo.dimension()), chunkGenerator, biomeProvider);
        }
        this.addLevel(serverLevel);
        this.initWorld(serverLevel, serverLevelData, worldOptions);
    }
    
    public void initWorld(final ServerLevel serverLevel, final PrimaryLevelData serverLevelData, final WorldOptions worldOptions) {
        final boolean isDebugWorld = this.worldData.isDebugWorld();
        if (serverLevel.generator != null) {
            serverLevel.getWorld().getPopulators().addAll(serverLevel.generator.getDefaultPopulators(serverLevel.getWorld()));
        }
        this.initWorldBorder(serverLevelData, serverLevel);
        this.server.getPluginManager().callEvent(new WorldInitEvent(serverLevel.getWorld()));
        if (!serverLevelData.isInitialized()) {
            try {
                if (!UniverseConfig.disableInitialWorldSpawn) {
                    setInitialSpawn(serverLevel, serverLevelData, worldOptions.generateBonusChest(), isDebugWorld, serverLevel.levelLoadListener);
                }
                serverLevelData.setInitialized(true);
                if (isDebugWorld) {
                    this.setupDebugLevel(this.worldData);
                }
            }
            catch (final Throwable var28) {
                final CrashReport crashReport = CrashReport.forThrowable(var28, "Exception initializing level");
                try {
                    serverLevel.fillReportDetails(crashReport);
                }
                catch (final Throwable t) {}
                throw new ReportedException(crashReport);
            }
            serverLevelData.setInitialized(true);
        }
        final GlobalPos globalPos = this.selectLevelLoadFocusPos();
        serverLevel.levelLoadListener.updateFocus(globalPos.dimension(), new ChunkPos(globalPos.pos()));
        if (serverLevelData.getCustomBossEvents() != null) {
            this.getCustomBossEvents().load(serverLevelData.getCustomBossEvents(), this.registryAccess());
        }
    }
    
    private void initWorldBorder(final PrimaryLevelData serverLevelData, final ServerLevel serverLevel) {
        final ServerLevel serverLevel2 = serverLevel;
        final Optional<WorldBorder.Settings> legacyWorldBorderSettings = serverLevelData.getLegacyWorldBorderSettings();
        if (legacyWorldBorderSettings.isPresent()) {
            final WorldBorder.Settings settings = legacyWorldBorderSettings.get();
            final DimensionDataStorage dataStorage1 = serverLevel2.getDataStorage();
            if (dataStorage1.get(WorldBorder.TYPE) == null) {
                final double coordinateScale = serverLevel2.dimensionType().coordinateScale();
                final WorldBorder.Settings settings2 = new WorldBorder.Settings(settings.centerX() / coordinateScale, settings.centerZ() / coordinateScale, settings.damagePerBlock(), settings.safeZone(), settings.warningBlocks(), settings.warningTime(), settings.size(), settings.lerpTime(), settings.lerpTarget());
                final WorldBorder worldBorder = new WorldBorder(settings2);
                worldBorder.applyInitialSettings(serverLevel2.getGameTime());
                dataStorage1.set(WorldBorder.TYPE, worldBorder);
            }
            serverLevelData.setLegacyWorldBorderSettings(Optional.empty());
        }
        serverLevel.getWorldBorder().world = serverLevel;
        serverLevel.getWorldBorder().setAbsoluteMaxSize(this.getAbsoluteMaxWorldSize());
        this.getPlayerList().addWorldborderListener(serverLevel);
    }
    
    private static void setInitialSpawn(final ServerLevel level, final ServerLevelData levelData, final boolean generateBonusChest, final boolean debug, final LevelLoadListener levelLoadListener) {
        if (SharedConstants.DEBUG_ONLY_GENERATE_HALF_THE_WORLD && SharedConstants.DEBUG_WORLD_RECREATE) {
            levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), new BlockPos(0, 64, -100), 0.0f, 0.0f));
        }
        else if (debug) {
            levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), BlockPos.ZERO.above(80), 0.0f, 0.0f));
        }
        else {
            final ServerChunkCache chunkSource = level.getChunkSource();
            if (level.generator != null) {
                final Random rand = new Random(level.getSeed());
                final Location spawn = level.generator.getFixedSpawnLocation(level.getWorld(), rand);
                if (spawn != null) {
                    if (spawn.getWorld() != level.getWorld()) {
                        throw new IllegalStateException("Cannot set spawn point for " + levelData.getLevelName() + " to be in another world (" + spawn.getWorld().getName());
                    }
                    levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), CraftLocation.toBlockPosition(spawn), spawn.getYaw(), spawn.getPitch()));
                    return;
                }
            }
            final ChunkPos chunkPos = new ChunkPos(chunkSource.randomState().sampler().findSpawnPosition());
            levelLoadListener.start(LevelLoadListener.Stage.PREPARE_GLOBAL_SPAWN, 0);
            levelLoadListener.updateFocus(level.dimension(), chunkPos);
            int spawnHeight = chunkSource.getGenerator().getSpawnHeight(level);
            if (spawnHeight < level.getMinY()) {
                final BlockPos worldPosition = chunkPos.getWorldPosition();
                spawnHeight = level.getHeight(Heightmap.Types.WORLD_SURFACE, worldPosition.getX() + 8, worldPosition.getZ() + 8);
            }
            levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), chunkPos.getWorldPosition().offset(8, spawnHeight, 8), 0.0f, 0.0f));
            int i = 0;
            int i2 = 0;
            int i3 = 0;
            int i4 = -1;
            for (int i5 = 0; i5 < Mth.square(11); ++i5) {
                if (i >= -5 && i <= 5 && i2 >= -5 && i2 <= 5) {
                    final BlockPos spawnPosInChunk = PlayerSpawnFinder.getSpawnPosInChunk(level, new ChunkPos(chunkPos.x + i, chunkPos.z + i2));
                    if (spawnPosInChunk != null) {
                        levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), spawnPosInChunk, 0.0f, 0.0f));
                        break;
                    }
                }
                if (i == i2 || (i < 0 && i == -i2) || (i > 0 && i == 1 - i2)) {
                    final int i6 = i3;
                    i3 = -i4;
                    i4 = i6;
                }
                i += i3;
                i2 += i4;
            }
            if (generateBonusChest) {
                level.registryAccess().lookup((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).flatMap(registry -> registry.get(MiscOverworldFeatures.BONUS_CHEST)).ifPresent(holder -> holder.value().place(level, chunkSource.getGenerator(), level.random, levelData.getRespawnData().pos()));
            }
            levelLoadListener.finish(LevelLoadListener.Stage.PREPARE_GLOBAL_SPAWN);
        }
    }
    
    private void setupDebugLevel(final WorldData worldData) {
        worldData.setDifficulty(Difficulty.PEACEFUL);
        worldData.setDifficultyLocked(true);
        final ServerLevelData serverLevelData = worldData.overworldData();
        serverLevelData.setRaining(false);
        serverLevelData.setThundering(false);
        serverLevelData.setClearWeatherTime(1000000000);
        serverLevelData.setDayTime(6000L);
        serverLevelData.setGameType(GameType.SPECTATOR);
    }
    
    public void prepareLevel(final ServerLevel serverLevel) {
        this.prepareLevel(serverLevel, false);
    }
    
    public void prepareLevel(final ServerLevel serverLevel, final boolean async) {
        this.forceTicks = true;
        final ChunkLoadCounter chunkLoadCounter = new ChunkLoadCounter();
        chunkLoadCounter.track(serverLevel, () -> {
            final TicketStorage ticketStorage = serverLevel.getDataStorage().get(TicketStorage.TYPE);
            if (ticketStorage != null) {
                ticketStorage.activateAllDeactivatedTickets();
            }
            return;
        });
        serverLevel.levelLoadListener.start(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS, chunkLoadCounter.totalChunks());
        do {
            serverLevel.levelLoadListener.update(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS, chunkLoadCounter.readyChunks(), chunkLoadCounter.totalChunks());
            if (async) {
                this.executeBlocking(this::executeModerately);
            }
            else {
                this.executeModerately();
            }
        } while (chunkLoadCounter.pendingChunks() > 0);
        serverLevel.levelLoadListener.finish(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS);
        serverLevel.setSpawnSettings(serverLevel.isSpawningMonsters());
        this.updateEffectiveRespawnData();
        this.forceTicks = false;
        if (async) {
            this.executeBlocking(() -> new WorldLoadEvent(serverLevel.getWorld()).callEvent());
        }
        else {
            new WorldLoadEvent(serverLevel.getWorld()).callEvent();
        }
    }
    
    protected GlobalPos selectLevelLoadFocusPos() {
        return this.worldData.overworldData().getRespawnData().globalPos();
    }
    
    public GameType getDefaultGameType() {
        return this.worldData.getGameType();
    }
    
    public boolean isHardcore() {
        return this.worldData.isHardcore();
    }
    
    public abstract LevelBasedPermissionSet operatorUserPermissions();
    
    public abstract PermissionSet getFunctionCompilationPermissions();
    
    public abstract boolean shouldRconBroadcast();
    
    public boolean saveAllChunks(final boolean suppressLogs, final boolean flush, final boolean force) {
        return this.saveAllChunks(suppressLogs, flush, force, false);
    }
    
    public boolean saveAllChunks(final boolean suppressLogs, final boolean flush, final boolean force, final boolean close) {
        if (this.overworld() != null) {
            this.scoreboard.storeToSaveDataIfDirty(this.overworld().getDataStorage().computeIfAbsent(ScoreboardSaveData.TYPE));
        }
        boolean flag = false;
        for (final ServerLevel serverLevel : this.levelsArray) {
            if (!suppressLogs) {
                MinecraftServer.LOGGER.info("Saving chunks for level '{}'/{}", serverLevel, serverLevel.dimension().identifier());
            }
            serverLevel.save(null, flush, SharedConstants.DEBUG_DONT_SAVE_WORLD || (serverLevel.noSave && !force), close);
            flag = true;
        }
        if (flush) {
            for (final ServerLevel serverLevel : this.levelsArray) {
                MinecraftServer.LOGGER.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", serverLevel.getChunkSource().chunkMap.getStorageName());
            }
            MinecraftServer.LOGGER.info("ThreadedAnvilChunkStorage: All dimensions are saved");
        }
        return flag;
    }
    
    public boolean saveEverything(final boolean suppressLogs, final boolean flush, final boolean force) {
        boolean var4;
        try {
            this.isSaving = true;
            this.getPlayerList().saveAll();
            var4 = this.saveAllChunks(suppressLogs, flush, force);
        }
        finally {
            this.isSaving = false;
        }
        return var4;
    }
    
    @Override
    public void close() {
        this.stopServer();
    }
    
    public final boolean hasStopped() {
        synchronized (this.stopLock) {
            return this.hasStopped;
        }
    }
    
    public void stopServer() {
        synchronized (this.stopLock) {
            if (this.hasStopped) {
                return;
            }
            this.hasStopped = true;
        }
        if (!this.hasLoggedStop && this.isDebugging()) {
            TraceUtil.dumpTraceForThread("Server stopped");
        }
        this.shutdownThread = Thread.currentThread();
        WatchdogThread.doStop();
        this.packetProcessor.close();
        MinecraftServer.LOGGER.info("Stopping server");
        Commands.COMMAND_SENDING_POOL.shutdownNow();
        if (this.server != null) {
            this.server.spark.disable();
            this.server.disablePlugins();
            this.server.waitForAsyncTasksShutdown();
        }
        if (PluginInitializerManager.instance().pluginRemapper != null) {
            PluginInitializerManager.instance().pluginRemapper.shutdown();
        }
        this.getConnection().stop();
        this.isSaving = true;
        if (this.playerList != null) {
            MinecraftServer.LOGGER.info("Saving players");
            this.playerList.saveAll();
            this.playerList.removeAll(this.isRestarting);
            try {
                Thread.sleep(100L);
            }
            catch (final InterruptedException ex) {}
        }
        MinecraftServer.LOGGER.info("Saving worlds");
        for (final ServerLevel serverLevel : this.levelsArray) {
            if (serverLevel != null) {
                serverLevel.noSave = false;
            }
        }
        for (final ServerLevel world : this.levelsArray) {
            world.getChunkSource().deactivateTicketsOnClosing();
        }
        this.saveAllChunks(false, true, false, true);
        this.isSaving = false;
        this.resources.close();
        try {
            this.storageSource.close();
        }
        catch (final IOException var4) {
            MinecraftServer.LOGGER.error("Failed to unlock level {}", this.storageSource.getLevelId(), var4);
        }
        MCUtil.ASYNC_EXECUTOR.shutdown();
        try {
            MCUtil.ASYNC_EXECUTOR.awaitTermination(30L, TimeUnit.SECONDS);
        }
        catch (final InterruptedException ex2) {}
        if (SpigotConfig.saveUserCacheOnStopOnly) {
            MinecraftServer.LOGGER.info("Saving usercache.json");
            this.services().nameToIdCache().save(false);
        }
        MinecraftServer.LOGGER.info("Waiting for all RegionFile I/O tasks to complete...");
        MoonriseRegionFileIO.flush(this);
        MinecraftServer.LOGGER.info("All RegionFile I/O tasks to complete");
        if (this instanceof DedicatedServer) {
            MoonriseCommon.haltExecutors();
        }
        Threads.close();
        Util.shutdownExecutors();
        try {
            TerminalConsoleAppender.close();
        }
        catch (final Exception ex3) {}
        CustomLogManager.forceReset();
        this.onServerExit();
    }
    
    public String getLocalIp() {
        return this.localIp;
    }
    
    public void setLocalIp(final String localIp) {
        this.localIp = localIp;
    }
    
    public boolean isRunning() {
        return this.running;
    }
    
    public void halt(final boolean waitForShutdown) {
        this.safeShutdown(waitForShutdown, false);
    }
    
    public void safeShutdown(final boolean waitForShutdown, final boolean isRestarting) {
        this.isRestarting = isRestarting;
        this.hasLoggedStop = true;
        if (this.isDebugging()) {
            TraceUtil.dumpTraceForThread("Server stopped");
        }
        this.running = false;
        if (waitForShutdown) {
            try {
                this.serverThread.join();
            }
            catch (final InterruptedException var3) {
                MinecraftServer.LOGGER.error("Error while shutting down", var3);
            }
        }
    }
    
    private void initTickSchedule() {
        long interval;
        if (this.isPaused() || !this.tickRateManager.isSprinting()) {
            interval = this.tickRateManager.nanosecondsPerTick();
        }
        else {
            interval = 0L;
        }
        this.tickSchedule.setNextPeriod(this.nextTickTimeNanos, interval);
        this.lastTickStart = Long.MIN_VALUE;
        this.scheduledTickStart = this.tickSchedule.getDeadline(interval);
    }
    
    private void recordEndOfTick() {
        final long prevStart = this.lastTickStart;
        final long currStart = this.currentTickStart;
        this.lastTickStart = this.currentTickStart;
        final long scheduledStart = this.scheduledTickStart;
        this.scheduledTickStart = this.nextTickTimeNanos;
        final long now = Util.getNanos();
        final TickTime time = new TickTime(prevStart, scheduledStart, currStart, 0L, now, 0L, this.taskExecutionTime, 0L, false);
        this.taskExecutionTime = 0L;
        this.addTickTime(time);
    }
    
    private void runAllTasksAtTickStart() {
        this.startMeasuringTaskExecutionTime();
        while (super.pollTask()) {
            this.moonrise$executeMidTickTasks();
            this.packetProcessor.executeSinglePacket();
        }
        while (this.packetProcessor.executeSinglePacket()) {
            this.moonrise$executeMidTickTasks();
        }
        for (final ServerLevel world : this.getAllLevels()) {
            world.moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates();
            world.getChunkSource().mainThreadProcessor.executeAllRecentInternalTasks();
            world.moonrise$getChunkTaskScheduler().executeAllRecentlyQueuedMainThreadTasks();
        }
        this.finishMeasuringTaskExecutionTime();
    }
    
    private void recordTaskExecutionTimeWhileWaiting() {
        this.waitingForNextTick = true;
        final boolean isLoggingEnabled = this.isTickTimeLoggingEnabled();
        try {
            final long deadline = this.nextTickTimeNanos;
            while (true) {
                final long start = Util.getNanos();
                if (start - deadline >= 0L) {
                    break;
                }
                while (this.pollTask() && Util.getNanos() - deadline < 0L) {}
                final long now = Util.getNanos();
                this.taskExecutionTime += now - start;
                final long toWait = deadline - now;
                if (toWait <= 0L) {
                    break;
                }
                LockSupport.parkNanos("waiting for tick or tasks", toWait);
                if (!isLoggingEnabled) {
                    continue;
                }
                this.idleTimeNanos += Util.getNanos() - now;
            }
        }
        finally {
            this.waitingForNextTick = false;
        }
    }
    
    protected void runServer() {
        try {
            if (!this.initServer()) {
                throw new IllegalStateException("Failed to initialize server");
            }
            this.nextTickTimeNanos = Util.getNanos();
            this.initTickSchedule();
            this.statusIcon = this.loadStatusIcon().orElse(null);
            this.status = this.buildServerStatus();
            this.server.spark.enableBeforePlugins();
            MinecraftServer.LOGGER.info("Running delayed init tasks");
            new RegionizedServerInitEvent().callEvent();
            this.server.getScheduler().mainThreadHeartbeat();
            final long actualDoneTimeMs = System.currentTimeMillis() - Main.BOOT_TIME.toEpochMilli();
            MinecraftServer.LOGGER.info("Done ({})! For help, type \"help\"", String.format(Locale.ROOT, "%.3fs", actualDoneTimeMs / 1000.0));
            WatchdogThread.tick();
            WatchdogThread.hasStarted = true;
            if (GlobalConfiguration.isFirstStart) {
                MinecraftServer.LOGGER.info("*************************************************************************************");
                MinecraftServer.LOGGER.info("This is the first time you're starting this server.");
                MinecraftServer.LOGGER.info("It's recommended you read our 'Getting Started' documentation for guidance.");
                MinecraftServer.LOGGER.info("View this and more helpful information here: https://docs.papermc.io/paper/next-steps");
                MinecraftServer.LOGGER.info("*************************************************************************************");
            }
            while (this.running) {
                final long tickStart = System.nanoTime();
                long l;
                if (!this.isPaused() && this.tickRateManager.isSprinting() && this.tickRateManager.checkShouldSprintThisTick()) {
                    l = 0L;
                    this.tickSchedule.setNextPeriod(tickStart, l);
                }
                else {
                    l = this.tickRateManager.nanosecondsPerTick();
                    final long ticksBehind = Math.max(1L, this.tickSchedule.getPeriodsAhead(l, tickStart));
                    final long catchup = Math.max(1, 5);
                    if (ticksBehind > catchup) {
                        final long difference = ticksBehind - catchup;
                        this.tickSchedule.advanceBy(difference, l);
                    }
                    this.tickSchedule.advanceBy(1L, l);
                }
                this.nextTickTimeNanos = this.tickSchedule.getDeadline(l);
                this.lastOverloadWarningNanos = this.nextTickTimeNanos;
                this.currentTickStart = tickStart;
                ++MinecraftServer.currentTick;
                final boolean flag = l == 0L;
                if (this.debugCommandProfilerDelayStart) {
                    this.debugCommandProfilerDelayStart = false;
                    this.debugCommandProfiler = new TimeProfiler(Util.getNanos(), this.tickCount);
                }
                this.processPacketsAndTick(flag);
                this.mayHaveDelayedTasks = true;
                this.delayedTasksMaxNextTickTimeNanos = Math.max(Util.getNanos() + l, this.nextTickTimeNanos);
                this.startMeasuringTaskExecutionTime();
                this.recordTaskExecutionTimeWhileWaiting();
                this.finishMeasuringTaskExecutionTime();
                if (flag) {
                    this.tickRateManager.endTickWork();
                }
                this.logFullTickTime();
                this.isReady = true;
            }
        }
        catch (final Throwable var69) {
            MinecraftServer.LOGGER.error("Encountered an unexpected exception", var69);
            final CrashReport crashReport = constructOrExtractCrashReport(var69);
            this.fillSystemReport(crashReport.getSystemReport());
            final Path path = this.getServerDirectory().resolve("crash-reports").resolve("crash-" + Util.getFilenameFormattedDateTime() + "-server.txt");
            if (crashReport.saveToFile(path, ReportType.CRASH)) {
                MinecraftServer.LOGGER.error("This crash report has been saved to: {}", path.toAbsolutePath());
            }
            else {
                MinecraftServer.LOGGER.error("We were unable to save this crash report to disk.");
            }
            this.onServerCrash(crashReport);
            try {
                this.stopped = true;
                this.stopServer();
            }
            catch (final Throwable var70) {
                MinecraftServer.LOGGER.error("Exception stopping the server", var70);
            }
        }
        finally {
            try {
                this.stopped = true;
                this.stopServer();
            }
            catch (final Throwable var71) {
                MinecraftServer.LOGGER.error("Exception stopping the server", var71);
            }
        }
    }
    
    private void logFullTickTime() {
        final long nanos = Util.getNanos();
        if (this.isTickTimeLoggingEnabled()) {
            this.getTickTimeLogger().logSample(nanos - this.lastTickNanos);
        }
        this.lastTickNanos = nanos;
    }
    
    private void startMeasuringTaskExecutionTime() {
        if (this.isTickTimeLoggingEnabled()) {
            this.taskExecutionStartNanos = Util.getNanos();
            this.idleTimeNanos = 0L;
        }
    }
    
    private void finishMeasuringTaskExecutionTime() {
        if (this.isTickTimeLoggingEnabled()) {
            final SampleLogger tickTimeLogger = this.getTickTimeLogger();
            tickTimeLogger.logPartialSample(Util.getNanos() - this.taskExecutionStartNanos - this.idleTimeNanos, TpsDebugDimensions.SCHEDULED_TASKS.ordinal());
            tickTimeLogger.logPartialSample(this.idleTimeNanos, TpsDebugDimensions.IDLE.ordinal());
        }
    }
    
    private static CrashReport constructOrExtractCrashReport(final Throwable cause) {
        ReportedException reportedException = null;
        for (Throwable throwable = cause; throwable != null; throwable = throwable.getCause()) {
            if (throwable instanceof final ReportedException ex) {
                final ReportedException reportedException2 = reportedException = ex;
            }
        }
        CrashReport report;
        if (reportedException != null) {
            report = reportedException.getReport();
            if (reportedException != cause) {
                report.addCategory("Wrapped in").setDetailError("Wrapping exception", cause);
            }
        }
        else {
            report = new CrashReport("Exception in server tick loop", cause);
        }
        return report;
    }
    
    private boolean haveTime() {
        return this.forceTicks || this.runningTask() || Util.getNanos() < (this.mayHaveDelayedTasks ? this.delayedTasksMaxNextTickTimeNanos : this.nextTickTimeNanos);
    }
    
    private void executeModerately() {
        this.runAllTasks();
        LockSupport.parkNanos("executing tasks", 1000L);
    }
    
    public static boolean throwIfFatalException() {
        final RuntimeException runtimeException = MinecraftServer.fatalException.get();
        if (runtimeException != null) {
            throw runtimeException;
        }
        return true;
    }
    
    public static void setFatalException(final RuntimeException fatalException) {
        MinecraftServer.fatalException.compareAndSet(null, fatalException);
    }
    
    @Override
    public void managedBlock(final BooleanSupplier isDone) {
        super.managedBlock(() -> throwIfFatalException() && isDone.getAsBoolean());
    }
    
    public NotificationManager notificationManager() {
        return this.notificationManager;
    }
    
    protected void waitUntilNextTick() {
        this.waitingForNextTick = true;
        try {
            this.managedBlock(() -> Util.getNanos() - this.nextTickTimeNanos >= 0L);
        }
        finally {
            this.waitingForNextTick = false;
        }
    }
    
    public void waitForTasks() {
        final boolean isTickTimeLoggingEnabled = this.isTickTimeLoggingEnabled();
        final long l = isTickTimeLoggingEnabled ? Util.getNanos() : 0L;
        final long l2 = this.waitingForNextTick ? (this.nextTickTimeNanos - Util.getNanos()) : 100000L;
        LockSupport.parkNanos("waiting for tasks", l2);
        if (isTickTimeLoggingEnabled) {
            this.idleTimeNanos += Util.getNanos() - l;
        }
    }
    
    @Override
    public TickTask wrapRunnable(Runnable runnable) {
        if (this.hasStopped && Thread.currentThread().equals(this.shutdownThread)) {
            runnable.run();
            runnable = (() -> {});
        }
        return new TickTask(this.tickCount, runnable);
    }
    
    @Override
    protected boolean shouldRun(final TickTask runnable) {
        return runnable.getTick() + 1 < this.tickCount || this.haveTime();
    }
    
    @Override
    public boolean pollTask() {
        final boolean flag = this.packetProcessor.executeSinglePacket() | this.pollTaskInternal();
        return this.mayHaveDelayedTasks = flag;
    }
    
    private boolean pollTaskInternal() {
        if (super.pollTask()) {
            this.moonrise$executeMidTickTasks();
            return true;
        }
        boolean ret = false;
        if (this.tickRateManager.isSprinting() || this.shouldRunAllTasks() || this.haveTime()) {
            for (final ServerLevel serverLevel : this.levelsArray) {
                if (serverLevel.getChunkSource().pollTask()) {
                    ret = true;
                }
            }
        }
        return ret;
    }
    
    @Override
    public void doRunTask(final TickTask task) {
        super.doRunTask(task);
    }
    
    private Optional<ServerStatus.Favicon> loadStatusIcon() {
        final Optional<Path> optional = Optional.of(this.getFile("server-icon.png")).filter(path -> Files.isRegularFile(path, new LinkOption[0])).or(() -> this.storageSource.getIconFile().filter(path -> Files.isRegularFile(path, new LinkOption[0])));
        return optional.flatMap(path -> {
            try {
                final byte[] allBytes = Files.readAllBytes(path);
                final PngInfo pngInfo = PngInfo.fromBytes(allBytes);
                if (pngInfo.width() == 64 && pngInfo.height() == 64) {
                    return Optional.of(new ServerStatus.Favicon(allBytes));
                }
                else {
                    throw new IllegalArgumentException("Invalid world icon size [" + pngInfo.width() + ", " + pngInfo.height() + "], but expected [64, 64]");
                }
            }
            catch (final Exception var3) {
                MinecraftServer.LOGGER.error("Couldn't load server icon", var3);
                return Optional.empty();
            }
        });
    }
    
    public Optional<Path> getWorldScreenshotFile() {
        return this.storageSource.getIconFile();
    }
    
    public Path getServerDirectory() {
        return Path.of("", new String[0]);
    }
    
    public ServerActivityMonitor getServerActivityMonitor() {
        return this.serverActivityMonitor;
    }
    
    public void onServerCrash(final CrashReport report) {
    }
    
    public void onServerExit() {
    }
    
    public boolean isPaused() {
        return false;
    }
    
    public void tickServer(final BooleanSupplier hasTimeLeft) {
        WatchdogThread.tick();
        final long nanos = Util.getNanos();
        final int i = this.pauseWhenEmptySeconds() * 20;
        this.removeDisabledPluginsBlockingSleep();
        if (i > 0) {
            if (this.playerList.getPlayerCount() == 0 && !this.tickRateManager.isSprinting() && this.pluginsBlockingSleep.isEmpty()) {
                ++this.emptyTicks;
            }
            else {
                this.emptyTicks = 0;
            }
            if (this.emptyTicks >= i) {
                this.server.spark.tickStart();
                if (this.emptyTicks == i) {
                    MinecraftServer.LOGGER.info("Server empty for {} seconds, pausing", (Object)this.pauseWhenEmptySeconds());
                    this.autoSave();
                }
                this.server.getScheduler().mainThreadHeartbeat();
                Runnable task;
                while ((task = this.processQueue.poll()) != null) {
                    task.run();
                }
                for (final ServerLevel level : this.levels.values()) {
                    level.getChunkSource().tick(() -> true, false);
                }
                this.server.spark.executeMainThreadTasks();
                this.tickConnection();
                this.server.spark.tickEnd((System.nanoTime() - this.currentTickStart) / 1000000.0);
                return;
            }
        }
        this.server.spark.tickStart();
        new ServerTickStartEvent(this.tickCount + 1).callEvent();
        ++this.tickCount;
        this.tickRateManager.tick();
        this.tickChildren(hasTimeLeft);
        if (nanos - this.lastServerStatus >= MinecraftServer.STATUS_EXPIRE_TIME_NANOS) {
            this.lastServerStatus = nanos;
            this.status = this.buildServerStatus();
        }
        --this.ticksUntilAutosave;
        int playerSaveInterval = GlobalConfiguration.get().playerAutoSave.rate;
        if (playerSaveInterval < 0) {
            playerSaveInterval = this.autosavePeriod;
        }
        final boolean fullSave = this.autosavePeriod > 0 && this.tickCount % this.autosavePeriod == 0;
        try {
            this.isSaving = true;
            if (playerSaveInterval > 0) {
                this.playerList.saveAll(playerSaveInterval);
            }
            for (final ServerLevel level2 : this.levelsArray) {
                if (!level2.inUnloadState && level2.autoSaveInterval > 0L) {
                    level2.saveIncrementally(fullSave);
                }
            }
        }
        finally {
            this.isSaving = false;
        }
        this.runAllTasks();
        this.server.spark.executeMainThreadTasks();
        final long endTime = System.nanoTime();
        final long remaining = this.nextTickTimeNanos - endTime;
        new ServerTickEndEvent(this.tickCount, (endTime - this.currentTickStart) / 1000000.0, remaining).callEvent();
        this.server.spark.tickEnd((endTime - this.currentTickStart) / 1000000.0);
        final long l = Util.getNanos() - nanos;
        final int i2 = this.tickCount % 100;
        this.aggregatedTickTimesNanos -= this.tickTimesNanos[i2];
        this.aggregatedTickTimesNanos += l;
        this.tickTimesNanos[i2] = l;
        this.smoothedTickTimeMillis = this.smoothedTickTimeMillis * 0.8f + l / (float)TimeUtil.NANOSECONDS_PER_MILLISECOND * 0.19999999f;
        this.logTickMethodTime(nanos);
    }
    
    protected void processPacketsAndTick(final boolean sprinting) {
        final ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("tick");
        this.tickFrame.start();
        this.runAllTasksAtTickStart();
        this.tickServer(sprinting ? (() -> false) : this::haveTime);
        final Throwable crash = this.chunkSystemCrash;
        if (crash != null) {
            this.chunkSystemCrash = null;
            throw new RuntimeException("Chunk system crash propagated to tick()", crash);
        }
        this.tickFrame.end();
        this.recordEndOfTick();
        profilerFiller.pop();
    }
    
    private void autoSave() {
        this.ticksUntilAutosave = this.autosavePeriod;
        MinecraftServer.LOGGER.debug("Autosave started");
        this.saveEverything(true, false, false);
        MinecraftServer.LOGGER.debug("Autosave finished");
    }
    
    private void logTickMethodTime(final long startTime) {
        if (this.isTickTimeLoggingEnabled()) {
            this.getTickTimeLogger().logPartialSample(Util.getNanos() - startTime, TpsDebugDimensions.TICK_SERVER_METHOD.ordinal());
        }
    }
    
    private int computeNextAutosaveInterval() {
        float f;
        if (this.tickRateManager.isSprinting()) {
            final long l = this.getAverageTickTimeNanos() + 1L;
            f = TimeUtil.NANOSECONDS_PER_SECOND / (float)l;
        }
        else {
            f = this.tickRateManager.tickrate();
        }
        final int i = 300;
        return Math.max(100, (int)(f * 300.0f));
    }
    
    public void onTickRateChanged() {
        final int i = this.computeNextAutosaveInterval();
        if (i < this.ticksUntilAutosave) {
            this.ticksUntilAutosave = i;
        }
    }
    
    protected abstract SampleLogger getTickTimeLogger();
    
    public abstract boolean isTickTimeLoggingEnabled();
    
    private ServerStatus buildServerStatus() {
        final ServerStatus.Players players = this.buildPlayerStatus();
        return new ServerStatus(PaperAdventure.asVanilla(this.motd), Optional.of(players), Optional.of(ServerStatus.Version.current()), Optional.ofNullable(this.statusIcon), this.enforceSecureProfile());
    }
    
    private ServerStatus.Players buildPlayerStatus() {
        final List<ServerPlayer> players = this.playerList.getPlayers();
        final int maxPlayers = this.getMaxPlayers();
        if (this.hidesOnlinePlayers()) {
            return new ServerStatus.Players(maxPlayers, players.size(), List.of());
        }
        final int min = Math.min(players.size(), SpigotConfig.playerSample);
        final ObjectArrayList<NameAndId> list = new ObjectArrayList<NameAndId>(min);
        final int randomInt = Mth.nextInt(this.random, 0, players.size() - min);
        for (int i = 0; i < min; ++i) {
            final ServerPlayer serverPlayer = players.get(randomInt + i);
            list.add(serverPlayer.allowsListing() ? serverPlayer.nameAndId() : MinecraftServer.ANONYMOUS_PLAYER_PROFILE);
        }
        Util.shuffle(list, this.random);
        return new ServerStatus.Players(maxPlayers, players.size(), list);
    }
    
    protected void tickChildren(final BooleanSupplier hasTimeLeft) {
        this.getPlayerList().getPlayers().forEach(serverPlayer1 -> serverPlayer1.connection.suspendFlushing());
        this.server.getScheduler().mainThreadHeartbeat();
        ((FoliaGlobalRegionScheduler)Bukkit.getGlobalRegionScheduler()).tick();
        for (final EntityScheduler scheduler : this.entitySchedulerTickList.getAllSchedulers()) {
            if (!scheduler.isRetired()) {
                scheduler.executeTick();
            }
        }
        ClickCallbackProviderImpl.ADVENTURE_CLICK_MANAGER.handleQueue();
        ClickCallbackProviderImpl.DIALOG_CLICK_MANAGER.handleQueue();
        this.getFunctions().tick();
        this.updateEffectiveRespawnData();
        while (!this.processQueue.isEmpty()) {
            this.processQueue.remove().run();
        }
        this.isIteratingOverLevels = true;
        this.worldTicker.tick(hasTimeLeft, this.levelsArray, this.tickCount);
        this.isIteratingOverLevels = false;
        this.tickConnection();
        this.playerList.tick();
        this.debugSubscribers.tick();
        if (this.tickRateManager.runsNormally()) {
            GameTestTicker.SINGLETON.tick();
        }
        for (final Runnable runnable : this.tickables) {
            runnable.run();
        }
        for (final ServerPlayer serverPlayer : this.playerList.getPlayers()) {
            serverPlayer.connection.resumeFlushing();
        }
        this.serverActivityMonitor.tick();
    }
    
    public void updateEffectiveRespawnData() {
        final ServerLevel serverLevel = this.findRespawnDimension();
        LevelData.RespawnData respawnData = serverLevel.serverLevelData.getRespawnData();
        respawnData = respawnData.withLevel(serverLevel.dimension());
        this.effectiveRespawnData = serverLevel.getWorldBorderAdjustedRespawnData(respawnData);
    }
    
    public void tickConnection() {
        this.getConnection().tick();
    }
    
    private void synchronizeTime(final ServerLevel level) {
        this.playerList.broadcastAll(new ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(), level.getGameRules().get(GameRules.ADVANCE_TIME)), level.dimension());
    }
    
    public void forceTimeSynchronization() {
        for (final ServerLevel serverLevel : this.levelsArray) {
            this.synchronizeTime(serverLevel);
        }
    }
    
    public void addTickable(final Runnable tickable) {
        this.tickables.add(tickable);
    }
    
    protected void setId(final String serverId) {
        this.serverId = serverId;
    }
    
    public boolean isShutdown() {
        return !this.serverThread.isAlive();
    }
    
    public Path getFile(final String path) {
        return this.getServerDirectory().resolve(path);
    }
    
    public final ServerLevel overworld() {
        return this.levels.get(Level.OVERWORLD);
    }
    
    public ServerLevel getLevel(final ResourceKey<Level> dimension) {
        return this.levels.get(dimension);
    }
    
    public void addLevel(final ServerLevel level) {
        final Map<ResourceKey<Level>, ServerLevel> oldLevels = this.levels;
        final Map<ResourceKey<Level>, ServerLevel> newLevels = (Map<ResourceKey<Level>, ServerLevel>)Maps.newLinkedHashMap((Map<?, ?>)oldLevels);
        newLevels.put(level.dimension(), level);
        this.levels = Collections.unmodifiableMap((Map<? extends ResourceKey<Level>, ? extends ServerLevel>)newLevels);
        this.levelsArray = newLevels.values().toArray(ServerLevel[]::new);
    }
    
    public void removeLevel(final ServerLevel level) {
        final Map<ResourceKey<Level>, ServerLevel> oldLevels = this.levels;
        final Map<ResourceKey<Level>, ServerLevel> newLevels = (Map<ResourceKey<Level>, ServerLevel>)Maps.newLinkedHashMap((Map<?, ?>)oldLevels);
        newLevels.remove(level.dimension());
        level.tickExecutor.shutdown();
        this.levels = Collections.unmodifiableMap((Map<? extends ResourceKey<Level>, ? extends ServerLevel>)newLevels);
        this.levelsArray = newLevels.values().toArray(ServerLevel[]::new);
    }
    
    public Set<ResourceKey<Level>> levelKeys() {
        return this.levels.keySet();
    }
    
    public Iterable<ServerLevel> getAllLevels() {
        return this.levels.values();
    }
    
    @Override
    public String getServerVersion() {
        return SharedConstants.getCurrentVersion().name();
    }
    
    @Override
    public int getPlayerCount() {
        return this.playerList.getPlayerCount();
    }
    
    public String[] getPlayerNames() {
        return this.playerList.getPlayerNamesArray();
    }
    
    @DontObfuscate
    public String getServerModName() {
        return ServerBuildInfo.buildInfo().brandName();
    }
    
    public SystemReport fillSystemReport(final SystemReport systemReport) {
        systemReport.setDetail("Server Running", () -> Boolean.toString(this.running));
        if (this.playerList != null) {
            systemReport.setDetail("Player Count", () -> this.playerList.getPlayerCount() + " / " + this.playerList.getMaxPlayers() + "; " + String.valueOf(this.playerList.getPlayers()));
        }
        systemReport.setDetail("Active Data Packs", () -> PackRepository.displayPackList(this.packRepository.getSelectedPacks()));
        systemReport.setDetail("Available Data Packs", () -> PackRepository.displayPackList(this.packRepository.getAvailablePacks()));
        systemReport.setDetail("Enabled Feature Flags", () -> FeatureFlags.REGISTRY.toNames(this.worldData.enabledFeatures()).stream().map((Function<? super Object, ?>)Identifier::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(", ")));
        systemReport.setDetail("World Generation", () -> this.worldData.worldGenSettingsLifecycle().toString());
        systemReport.setDetail("World Seed", () -> String.valueOf(this.worldData.worldGenOptions().seed()));
        final String identifier = "Suppressed Exceptions";
        final SuppressedExceptionCollector suppressedExceptions = this.suppressedExceptions;
        Objects.requireNonNull(suppressedExceptions);
        systemReport.setDetail(identifier, suppressedExceptions::dump);
        if (this.serverId != null) {
            systemReport.setDetail("Server Id", () -> this.serverId);
        }
        return this.fillServerSystemReport(systemReport);
    }
    
    public abstract SystemReport fillServerSystemReport(final SystemReport p0);
    
    public ModCheck getModdedStatus() {
        return ModCheck.identify("vanilla", this::getServerModName, "Server", MinecraftServer.class);
    }
    
    @Override
    public void sendSystemMessage(final net.minecraft.network.chat.Component message) {
        MinecraftServer.LOGGER.info(PaperAdventure.ANSI_SERIALIZER.serialize(PaperAdventure.asAdventure(message)));
    }
    
    public KeyPair getKeyPair() {
        return Objects.requireNonNull(this.keyPair);
    }
    
    public int getPort() {
        return this.port;
    }
    
    public void setPort(final int port) {
        this.port = port;
    }
    
    public GameProfile getSingleplayerProfile() {
        return this.singleplayerProfile;
    }
    
    public void setSingleplayerProfile(final GameProfile singleplayerProfile) {
        this.singleplayerProfile = singleplayerProfile;
    }
    
    public boolean isSingleplayer() {
        return this.singleplayerProfile != null;
    }
    
    protected void initializeKeyPair() {
        MinecraftServer.LOGGER.info("Generating keypair");
        try {
            this.keyPair = Crypt.generateKeyPair();
        }
        catch (final CryptException var2) {
            throw new IllegalStateException("Failed to generate key pair", var2);
        }
    }
    
    public void setDifficulty(final ServerLevel level, final Difficulty difficulty, final CommandSourceStack source, final boolean forced) {
        final PrimaryLevelData worldData = level.serverLevelData;
        if (forced || !worldData.isDifficultyLocked()) {
            new WorldDifficultyChangeEvent(level.getWorld(), source, CraftDifficulty.toBukkit(difficulty)).callEvent();
            worldData.setDifficulty(worldData.isHardcore() ? Difficulty.HARD : difficulty);
            level.setSpawnSettings(level.isSpawningMonsters());
        }
    }
    
    public int getScaledTrackingDistance(final int trackingDistance) {
        return trackingDistance;
    }
    
    public void updateMobSpawningFlags() {
        for (final ServerLevel serverLevel : this.getAllLevels()) {
            serverLevel.setSpawnSettings(serverLevel.isSpawningMonsters());
        }
    }
    
    public void setDifficultyLocked(final boolean locked) {
        this.worldData.setDifficultyLocked(locked);
        this.getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
    }
    
    private void sendDifficultyUpdate(final ServerPlayer player) {
        final LevelData levelData = player.level().getLevelData();
        player.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
    }
    
    public boolean isDemo() {
        return this.isDemo;
    }
    
    public void setDemo(final boolean demo) {
        this.isDemo = demo;
    }
    
    public Map<String, String> getCodeOfConducts() {
        return Map.of();
    }
    
    public Optional<ServerResourcePackInfo> getServerResourcePack() {
        return Optional.empty();
    }
    
    public boolean isResourcePackRequired() {
        return this.getServerResourcePack().filter(ServerResourcePackInfo::isRequired).isPresent();
    }
    
    public abstract boolean isDedicatedServer();
    
    public abstract int getRateLimitPacketsPerSecond();
    
    public boolean usesAuthentication() {
        return this.onlineMode;
    }
    
    public void setUsesAuthentication(final boolean online) {
        this.onlineMode = online;
    }
    
    public boolean getPreventProxyConnections() {
        return this.preventProxyConnections;
    }
    
    public void setPreventProxyConnections(final boolean preventProxyConnections) {
        this.preventProxyConnections = preventProxyConnections;
    }
    
    public abstract boolean useNativeTransport();
    
    public boolean isIoUringEnabled() {
        return false;
    }
    
    public boolean allowFlight() {
        return true;
    }
    
    @Override
    public String getMotd() {
        return LegacyComponentSerializer.legacySection().serialize(this.motd);
    }
    
    public void setMotd(final String motd) {
        this.motd = ((ComponentSerializer<I, TextComponent, String>)LegacyComponentSerializer.legacySection()).deserializeOr(motd, Component.empty());
    }
    
    public Component motd() {
        return this.motd;
    }
    
    public void motd(final Component motd) {
        this.motd = motd;
    }
    
    public boolean isStopped() {
        return this.stopped;
    }
    
    public PlayerList getPlayerList() {
        return this.playerList;
    }
    
    public void setPlayerList(final PlayerList list) {
        this.playerList = list;
    }
    
    public abstract boolean isPublished();
    
    public void setDefaultGameType(final GameType gameMode) {
        this.worldData.setGameType(gameMode);
    }
    
    public int enforceGameTypeForPlayers(final GameType gameMode) {
        if (gameMode == null) {
            return 0;
        }
        int i = 0;
        for (final ServerPlayer serverPlayer : this.getPlayerList().getPlayers()) {
            final PlayerGameModeChangeEvent event = serverPlayer.setGameMode(gameMode, PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null);
            if (event != null) {
                if (event.isCancelled()) {
                    continue;
                }
                ++i;
            }
        }
        return i;
    }
    
    public ServerConnectionListener getConnection() {
        return (this.connection == null) ? (this.connection = new ServerConnectionListener(this)) : this.connection;
    }
    
    public boolean isReady() {
        return this.isReady;
    }
    
    public boolean publishServer(final GameType gameMode, final boolean commands, final int port) {
        return false;
    }
    
    public int getTickCount() {
        return this.tickCount;
    }
    
    public boolean isUnderSpawnProtection(final ServerLevel level, final BlockPos pos, final Player player) {
        return false;
    }
    
    public boolean repliesToStatus() {
        return true;
    }
    
    public boolean hidesOnlinePlayers() {
        return false;
    }
    
    public Proxy getProxy() {
        return this.proxy;
    }
    
    public int playerIdleTimeout() {
        return this.playerIdleTimeout;
    }
    
    public void setPlayerIdleTimeout(final int idleTimeout) {
        this.playerIdleTimeout = idleTimeout;
    }
    
    public Services services() {
        return this.services;
    }
    
    public ServerStatus getStatus() {
        return this.status;
    }
    
    public void invalidateStatus() {
        this.lastServerStatus = 0L;
    }
    
    public int getAbsoluteMaxWorldSize() {
        return 29999984;
    }
    
    @Override
    public boolean scheduleExecutables() {
        return super.scheduleExecutables() && !this.isStopped();
    }
    
    @Override
    public void executeIfPossible(final Runnable task) {
        if (this.isStopped()) {
            throw new ServerStopRejectedExecutionException("Server already shutting down");
        }
        super.executeIfPossible(task);
    }
    
    public Thread getRunningThread() {
        return this.serverThread;
    }
    
    public int getCompressionThreshold() {
        return 256;
    }
    
    public boolean enforceSecureProfile() {
        return false;
    }
    
    public long getNextTickTime() {
        return this.nextTickTimeNanos;
    }
    
    public DataFixer getFixerUpper() {
        return this.fixerUpper;
    }
    
    public ServerAdvancementManager getAdvancements() {
        return this.resources.managers.getAdvancements();
    }
    
    public ServerFunctionManager getFunctions() {
        return this.functionManager;
    }
    
    @Deprecated
    @DoNotUse
    public CompletableFuture<Void> reloadResources(final Collection<String> selectedIds) {
        return this.reloadResources(selectedIds, ServerResourcesReloadedEvent.Cause.PLUGIN);
    }
    
    public CompletableFuture<Void> reloadResources(final Collection<String> selectedIds, final ServerResourcesReloadedEvent.Cause cause) {
        final CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
            selectedIds.stream();
            final PackRepository packRepository = this.packRepository;
            Objects.requireNonNull(packRepository);
            final Stream stream;
            return (Object)stream.map(packRepository::getPack).filter(Objects::nonNull).map(Pack::open).collect(ImmutableList.toImmutableList());
        }, this).thenCompose(list -> {
            final CloseableResourceManager closeableResourceManager = new MultiPackResourceManager(PackType.SERVER_DATA, list);
            final List<Registry.PendingTags<?>> list2 = TagLoader.loadTagsForExistingRegistries(closeableResourceManager, this.registries.compositeAccess(), ReloadableRegistrarEvent.Cause.RELOAD);
            return ReloadableServerResources.loadResources(closeableResourceManager, this.registries, list2, this.worldData.enabledFeatures(), this.isDedicatedServer() ? Commands.CommandSelection.DEDICATED : Commands.CommandSelection.INTEGRATED, this.getFunctionCompilationPermissions(), this.executor, this).whenComplete((reloadableServerResources, throwable) -> {
                if (throwable != null) {
                    closeableResourceManager.close();
                }
                return;
            }).thenApply(reloadableServerResources -> new ReloadableResources(closeableResourceManager, reloadableServerResources));
        }).thenAcceptAsync(reloadableResources -> {
            PaperBrigadier.moveBukkitCommands(this.resources.managers().getCommands(), reloadableResources.managers().commands);
            this.resources.close();
            this.resources = reloadableResources;
            this.packRepository.setSelected(selectedIds, false);
            final WorldDataConfiguration worldDataConfiguration = new WorldDataConfiguration(getSelectedPacks(this.packRepository, true), this.worldData.enabledFeatures());
            this.worldData.setDataConfiguration(worldDataConfiguration);
            this.resources.managers.updateStaticRegistryTags();
            this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
            this.potionBrewing = this.potionBrewing.reload(this.worldData.enabledFeatures());
            if (Thread.currentThread() != this.serverThread) {
                return;
            }
            else {
                this.getPlayerList().getPlayers().iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final ServerPlayer player = iterator.next();
                    player.getAdvancements().save();
                }
                this.getPlayerList().reloadResources();
                this.functionManager.replaceLibrary(this.resources.managers.getFunctionLibrary());
                this.structureTemplateManager.onResourceManagerReload(this.resources.resourceManager);
                this.fuelValues = FuelValues.vanillaBurnTimes(this.registries.compositeAccess(), this.worldData.enabledFeatures());
                CraftBlockData.reloadCache();
                PaperCommands.INSTANCE.setValid();
                LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent((LifecycleEventType<LifecycleEventOwner, ? extends ReloadableRegistrarEvent<? super PaperCommands>, ?>)LifecycleEvents.COMMANDS, PaperCommands.INSTANCE, Plugin.class, ReloadableRegistrarEvent.Cause.RELOAD);
                final SimpleHelpMap helpMap = (SimpleHelpMap)this.server.getHelpMap();
                helpMap.clear();
                helpMap.initializeGeneralTopics();
                helpMap.initializeCommands();
                this.server.syncCommands();
                new ServerResourcesReloadedEvent(cause).callEvent();
                return;
            }
        }, (Executor)this);
        if (this.isSameThread()) {
            final CompletableFuture<Void> obj = completableFuture;
            Objects.requireNonNull(obj);
            this.managedBlock(obj::isDone);
        }
        return completableFuture;
    }
    
    public static WorldDataConfiguration configurePackRepository(final PackRepository packRepository, final WorldDataConfiguration initialDataConfig, final boolean initMode, final boolean safeMode) {
        final DataPackConfig dataPackConfig = initialDataConfig.dataPacks();
        final FeatureFlagSet featureFlagSet = initMode ? FeatureFlagSet.of() : initialDataConfig.enabledFeatures();
        final FeatureFlagSet featureFlagSet2 = initMode ? FeatureFlags.REGISTRY.allFlags() : initialDataConfig.enabledFeatures();
        packRepository.reload(true);
        if (safeMode) {
            return configureRepositoryWithSelection(packRepository, List.of("vanilla"), featureFlagSet, false);
        }
        final Set<String> set = (Set<String>)Sets.newLinkedHashSet();
        for (final String string : dataPackConfig.getEnabled()) {
            if (packRepository.isAvailable(string)) {
                set.add(string);
            }
            else {
                MinecraftServer.LOGGER.warn("Missing data pack {}", string);
            }
        }
        for (final Pack pack : packRepository.getAvailablePacks()) {
            final String id = pack.getId();
            if (!dataPackConfig.getDisabled().contains(id)) {
                final FeatureFlagSet requestedFeatures = pack.getRequestedFeatures();
                final boolean flag = set.contains(id);
                if (!flag && pack.getPackSource().shouldAddAutomatically()) {
                    if (requestedFeatures.isSubsetOf(featureFlagSet2)) {
                        MinecraftServer.LOGGER.info("Found new data pack {}, loading it automatically", id);
                        set.add(id);
                    }
                    else {
                        MinecraftServer.LOGGER.info("Found new data pack {}, but can't load it due to missing features {}", id, FeatureFlags.printMissingFlags(featureFlagSet2, requestedFeatures));
                    }
                }
                if (!flag || requestedFeatures.isSubsetOf(featureFlagSet2)) {
                    continue;
                }
                MinecraftServer.LOGGER.warn("Pack {} requires features {} that are not enabled for this world, disabling pack.", id, FeatureFlags.printMissingFlags(featureFlagSet2, requestedFeatures));
                set.remove(id);
            }
        }
        if (set.isEmpty()) {
            MinecraftServer.LOGGER.info("No datapacks selected, forcing vanilla");
            set.add("vanilla");
        }
        return configureRepositoryWithSelection(packRepository, set, featureFlagSet, true);
    }
    
    private static WorldDataConfiguration configureRepositoryWithSelection(final PackRepository packRepository, final Collection<String> selectedPacks, final FeatureFlagSet enabledFeatures, final boolean safeMode) {
        packRepository.setSelected(selectedPacks, true);
        enableForcedFeaturePacks(packRepository, enabledFeatures);
        final DataPackConfig selectedPacks2 = getSelectedPacks(packRepository, safeMode);
        final FeatureFlagSet featureFlagSet = packRepository.getRequestedFeatureFlags().join(enabledFeatures);
        return new WorldDataConfiguration(selectedPacks2, featureFlagSet);
    }
    
    private static void enableForcedFeaturePacks(final PackRepository packRepository, final FeatureFlagSet enabledFeatures) {
        final FeatureFlagSet requestedFeatureFlags = packRepository.getRequestedFeatureFlags();
        FeatureFlagSet featureFlagSet = enabledFeatures.subtract(requestedFeatureFlags);
        if (!featureFlagSet.isEmpty()) {
            final Set<String> set = new ObjectArraySet<String>(packRepository.getSelectedIds());
            for (final Pack pack : packRepository.getAvailablePacks()) {
                if (featureFlagSet.isEmpty()) {
                    break;
                }
                if (pack.getPackSource() != PackSource.FEATURE) {
                    continue;
                }
                final String id = pack.getId();
                final FeatureFlagSet requestedFeatures = pack.getRequestedFeatures();
                if (requestedFeatures.isEmpty() || !requestedFeatures.intersects(featureFlagSet) || !requestedFeatures.isSubsetOf(enabledFeatures)) {
                    continue;
                }
                if (!set.add(id)) {
                    throw new IllegalStateException("Tried to force '" + id + "', but it was already enabled");
                }
                MinecraftServer.LOGGER.info("Found feature pack ('{}') for requested feature, forcing to enabled", id);
                featureFlagSet = featureFlagSet.subtract(requestedFeatures);
            }
            packRepository.setSelected(set, true);
        }
    }
    
    private static DataPackConfig getSelectedPacks(final PackRepository packRepository, final boolean safeMode) {
        final Collection<String> selectedIds = packRepository.getSelectedIds();
        final List<String> list = (List<String>)ImmutableList.copyOf((Collection<?>)selectedIds);
        final List<String> list2 = safeMode ? packRepository.getAvailableIds().stream().filter(packId -> !selectedIds.contains(packId)).toList() : List.of();
        return new DataPackConfig(list, list2);
    }
    
    public void kickUnlistedPlayers() {
        if (this.isEnforceWhitelist() && this.isUsingWhitelist()) {
            final PlayerList playerList = this.getPlayerList();
            final UserWhiteList whiteList = playerList.getWhiteList();
            for (final ServerPlayer serverPlayer : Lists.newArrayList((Iterable<? extends ServerPlayer>)playerList.getPlayers())) {
                if (!whiteList.isWhiteListed(serverPlayer.nameAndId()) && !this.getPlayerList().isOp(serverPlayer.nameAndId())) {
                    serverPlayer.connection.disconnect(Component.text(SpigotConfig.whitelistMessage), PlayerKickEvent.Cause.WHITELIST);
                }
            }
        }
    }
    
    public PackRepository getPackRepository() {
        return this.packRepository;
    }
    
    public Commands getCommands() {
        return this.resources.managers.getCommands();
    }
    
    public CommandSourceStack createCommandSourceStack() {
        final ServerLevel serverLevel = this.findRespawnDimension();
        return new CommandSourceStack(this, Vec3.atLowerCornerOf(this.getRespawnData().pos()), Vec2.ZERO, serverLevel, LevelBasedPermissionSet.OWNER, "Server", net.minecraft.network.chat.Component.literal("Server"), this, null);
    }
    
    public ServerLevel findRespawnDimension() {
        final ResourceKey<Level> resourceKey = ((PrimaryLevelData)this.getWorldData().overworldData()).respawnDimension;
        final ServerLevel level = this.getLevel(resourceKey);
        return (level != null) ? level : this.overworld();
    }
    
    @DoNotUse
    @Deprecated(forRemoval = true)
    public void setRespawnData(final LevelData.RespawnData respawnData) {
        final ServerLevelData serverLevelData = this.worldData.overworldData();
        final LevelData.RespawnData respawnData2 = serverLevelData.getRespawnData();
        if (!respawnData2.equals(respawnData)) {
            serverLevelData.setSpawn(respawnData);
            this.getPlayerList().broadcastAll(new ClientboundSetDefaultSpawnPositionPacket(respawnData));
            this.updateEffectiveRespawnData();
        }
    }
    
    public LevelData.RespawnData getRespawnData() {
        return this.effectiveRespawnData;
    }
    
    @Override
    public boolean acceptsSuccess() {
        return true;
    }
    
    @Override
    public boolean acceptsFailure() {
        return true;
    }
    
    @Override
    public abstract boolean shouldInformAdmins();
    
    public RecipeManager getRecipeManager() {
        return this.resources.managers.getRecipeManager();
    }
    
    public ServerScoreboard getScoreboard() {
        return this.scoreboard;
    }
    
    public CommandStorage getCommandStorage() {
        if (this.commandStorage == null) {
            throw new NullPointerException("Called before server init");
        }
        return this.commandStorage;
    }
    
    public Stopwatches getStopwatches() {
        if (this.stopwatches == null) {
            throw new NullPointerException("Called before server init");
        }
        return this.stopwatches;
    }
    
    public CustomBossEvents getCustomBossEvents() {
        return this.customBossEvents;
    }
    
    public boolean isEnforceWhitelist() {
        return this.enforceWhitelist;
    }
    
    public void setEnforceWhitelist(final boolean enforceWhitelist) {
        this.enforceWhitelist = enforceWhitelist;
    }
    
    public boolean isUsingWhitelist() {
        return this.usingWhitelist;
    }
    
    public void setUsingWhitelist(final boolean usingWhitelist) {
        this.usingWhitelist = usingWhitelist;
    }
    
    public float getCurrentSmoothedTickTime() {
        return this.smoothedTickTimeMillis;
    }
    
    public ServerTickRateManager tickRateManager() {
        return this.tickRateManager;
    }
    
    public long getAverageTickTimeNanos() {
        return this.aggregatedTickTimesNanos / Math.min(100, Math.max(this.tickCount, 1));
    }
    
    public long[] getTickTimesNanos() {
        return this.tickTimesNanos;
    }
    
    public LevelBasedPermissionSet getProfilePermissions(final NameAndId nameAndId) {
        if (!this.getPlayerList().isOp(nameAndId)) {
            return LevelBasedPermissionSet.ALL;
        }
        final ServerOpListEntry serverOpListEntry = this.getPlayerList().getOps().get(nameAndId);
        if (serverOpListEntry != null) {
            return serverOpListEntry.permissions();
        }
        if (this.isSingleplayerOwner(nameAndId)) {
            return LevelBasedPermissionSet.OWNER;
        }
        if (this.isSingleplayer()) {
            return this.getPlayerList().isAllowCommandsForAllPlayers() ? LevelBasedPermissionSet.OWNER : LevelBasedPermissionSet.ALL;
        }
        return this.operatorUserPermissions();
    }
    
    public abstract boolean isSingleplayerOwner(final NameAndId p0);
    
    public void dumpServerProperties(final Path path) throws IOException {
    }
    
    private void saveDebugReport(final Path path) {
        final Path path2 = path.resolve("levels");
        try {
            for (final Map.Entry<ResourceKey<Level>, ServerLevel> entry : this.levels.entrySet()) {
                final Identifier identifier = entry.getKey().identifier();
                final Path path3 = path2.resolve(identifier.getNamespace()).resolve(identifier.getPath());
                Files.createDirectories(path3, (FileAttribute<?>[])new FileAttribute[0]);
                entry.getValue().saveDebugReport(path3);
            }
            this.dumpGameRules(path.resolve("gamerules.txt"));
            this.dumpClasspath(path.resolve("classpath.txt"));
            this.dumpMiscStats(path.resolve("stats.txt"));
            this.dumpThreads(path.resolve("threads.txt"));
            this.dumpServerProperties(path.resolve("server.properties.txt"));
            this.dumpNativeModules(path.resolve("modules.txt"));
        }
        catch (final IOException var7) {
            MinecraftServer.LOGGER.warn("Failed to save debug report", var7);
        }
    }
    
    private void dumpMiscStats(final Path path) throws IOException {
        try (final Writer bufferedWriter = Files.newBufferedWriter(path, new OpenOption[0])) {
            bufferedWriter.write(String.format(Locale.ROOT, "pending_tasks: %d\n", this.getPendingTasksCount()));
            bufferedWriter.write(String.format(Locale.ROOT, "average_tick_time: %f\n", this.getCurrentSmoothedTickTime()));
            bufferedWriter.write(String.format(Locale.ROOT, "tick_times: %s\n", Arrays.toString(this.tickTimesNanos)));
            bufferedWriter.write(String.format(Locale.ROOT, "queue: %s\n", Util.backgroundExecutor()));
        }
    }
    
    private void dumpGameRules(final Path path) throws IOException {
        try (final Writer bufferedWriter = Files.newBufferedWriter(path, new OpenOption[0])) {
            final List<String> list = (List<String>)Lists.newArrayList();
            final GameRules gameRules = this.worldData.getGameRules();
            gameRules.visitGameRuleTypes(new GameRuleTypeVisitor(this) {
                @Override
                public <T> void visit(final GameRule<T> rule) {
                    list.add(String.format(Locale.ROOT, "%s=%s\n", rule.getIdentifier(), gameRules.getAsString(rule)));
                }
            });
            for (final String string : list) {
                bufferedWriter.write(string);
            }
        }
    }
    
    private void dumpClasspath(final Path path) throws IOException {
        try (final Writer bufferedWriter = Files.newBufferedWriter(path, new OpenOption[0])) {
            final String property = System.getProperty("java.class.path");
            final String string = File.pathSeparator;
            for (final String string2 : Splitter.on(string).split(property)) {
                bufferedWriter.write(string2);
                bufferedWriter.write("\n");
            }
        }
    }
    
    private void dumpThreads(final Path path) throws IOException {
        final ThreadMXBean threadMxBean = ManagementFactory.getThreadMXBean();
        final ThreadInfo[] threadInfos = threadMxBean.dumpAllThreads(true, true);
        Arrays.sort(threadInfos, Comparator.comparing((Function<? super ThreadInfo, ? extends Comparable>)ThreadInfo::getThreadName));
        try (final Writer bufferedWriter = Files.newBufferedWriter(path, new OpenOption[0])) {
            for (final ThreadInfo threadInfo : threadInfos) {
                bufferedWriter.write(threadInfo.toString());
                bufferedWriter.write(10);
            }
        }
    }
    
    private void dumpNativeModules(final Path path) throws IOException {
        try (final Writer bufferedWriter = Files.newBufferedWriter(path, new OpenOption[0])) {
            List<NativeModuleLister.NativeModuleInfo> list;
            try {
                list = (List<NativeModuleLister.NativeModuleInfo>)Lists.newArrayList((Iterable<?>)NativeModuleLister.listModules());
            }
            catch (final Throwable var7) {
                MinecraftServer.LOGGER.warn("Failed to list native modules", var7);
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
                return;
            }
            list.sort(Comparator.comparing(nativeModuleInfo1 -> nativeModuleInfo1.name));
            for (final NativeModuleLister.NativeModuleInfo nativeModuleInfo : list) {
                bufferedWriter.write(nativeModuleInfo.toString());
                bufferedWriter.write(10);
            }
        }
    }
    
    @Override
    public boolean isSameThread() {
        return TickThread.isTickThread();
    }
    
    public boolean isDebugging() {
        return false;
    }
    
    public static MinecraftServer getServer() {
        return MinecraftServer.SERVER;
    }
    
    private ProfilerFiller createProfiler() {
        if (this.willStartRecordingMetrics) {
            this.metricsRecorder = ActiveMetricsRecorder.createStarted(new ServerMetricsSamplersProvider(Util.timeSource, this.isDedicatedServer()), Util.timeSource, Util.ioPool(), new MetricsPersister("server"), this.onMetricsRecordingStopped, path -> {
                this.executeBlocking(() -> this.saveDebugReport(path.resolve("server")));
                this.onMetricsRecordingFinished.accept(path);
                return;
            });
            this.willStartRecordingMetrics = false;
        }
        this.metricsRecorder.startTick();
        return SingleTickProfiler.decorateFiller(this.metricsRecorder.getProfiler(), SingleTickProfiler.createTickProfiler("Server"));
    }
    
    public void endMetricsRecordingTick() {
    }
    
    public boolean isRecordingMetrics() {
        return false;
    }
    
    public void startRecordingMetrics(final Consumer<ProfileResults> output, final Consumer<Path> onMetricsRecordingFinished) {
    }
    
    public void stopRecordingMetrics() {
    }
    
    public void finishRecordingMetrics() {
    }
    
    public void cancelRecordingMetrics() {
    }
    
    public Path getWorldPath(final LevelResource levelResource) {
        return this.storageSource.getLevelPath(levelResource);
    }
    
    public boolean forceSynchronousWrites() {
        return true;
    }
    
    public StructureTemplateManager getStructureManager() {
        return this.structureTemplateManager;
    }
    
    public WorldData getWorldData() {
        return this.worldData;
    }
    
    public RegistryAccess.Frozen registryAccess() {
        return this.registries.compositeAccess();
    }
    
    public LayeredRegistryAccess<RegistryLayer> registries() {
        return this.registries;
    }
    
    public ReloadableServerRegistries.Holder reloadableRegistries() {
        return this.resources.managers.fullRegistries();
    }
    
    public TextFilter createTextFilterForPlayer(final ServerPlayer player) {
        return TextFilter.DUMMY;
    }
    
    public ServerPlayerGameMode createGameModeForPlayer(final ServerPlayer player) {
        return this.isDemo() ? new DemoMode(player) : new ServerPlayerGameMode(player);
    }
    
    public GameType getForcedGameType() {
        return null;
    }
    
    public ResourceManager getResourceManager() {
        return this.resources.resourceManager;
    }
    
    public boolean isCurrentlySaving() {
        return this.isSaving;
    }
    
    public boolean isTimeProfilerRunning() {
        return this.debugCommandProfilerDelayStart || this.debugCommandProfiler != null;
    }
    
    public void startTimeProfiler() {
        this.debugCommandProfilerDelayStart = true;
    }
    
    public ProfileResults stopTimeProfiler() {
        if (this.debugCommandProfiler == null) {
            return EmptyProfileResults.EMPTY;
        }
        final ProfileResults profileResults = this.debugCommandProfiler.stop(Util.getNanos(), this.tickCount);
        this.debugCommandProfiler = null;
        return profileResults;
    }
    
    public int getMaxChainedNeighborUpdates() {
        return 1000000;
    }
    
    public void logChatMessage(final net.minecraft.network.chat.Component content, final ChatType.Bound boundChatType, final String header) {
        final Component string = PaperAdventure.asAdventure(boundChatType.decorate(content));
        if (header != null) {
            MinecraftServer.COMPONENT_LOGGER.info("[{}] {}", header, string);
        }
        else {
            MinecraftServer.COMPONENT_LOGGER.info("{}", string);
        }
    }
    
    public ChatDecorator getChatDecorator() {
        return this.improvedChatDecorator;
    }
    
    public boolean logIPs() {
        return true;
    }
    
    public void handleCustomClickAction(final Identifier id, final Optional<Tag> payload) {
        MinecraftServer.LOGGER.debug("Received custom click action {} with payload {}", id, payload.orElse(null));
    }
    
    @DoNotUse
    @Deprecated(forRemoval = true)
    public LevelLoadListener getLevelLoadListener() {
        throw new UnsupportedOperationException();
    }
    
    public boolean setAutoSave(final boolean autoSave) {
        boolean flag = false;
        for (final ServerLevel serverLevel : this.levelsArray) {
            if (serverLevel != null && serverLevel.noSave == autoSave) {
                serverLevel.noSave = !autoSave;
                flag = true;
            }
        }
        return flag;
    }
    
    public boolean isAutoSave() {
        for (final ServerLevel serverLevel : this.levelsArray) {
            if (serverLevel != null && !serverLevel.noSave) {
                return true;
            }
        }
        return false;
    }
    
    public <T> void onGameRuleChanged(final ServerLevel serverLevel, final GameRule<T> rule, final T value) {
        this.notificationManager().onGameRuleChanged(serverLevel, rule, value);
        if (rule == GameRules.REDUCED_DEBUG_INFO) {
            final byte b = (byte)(value ? 22 : 23);
            for (final ServerPlayer serverPlayer : serverLevel.players()) {
                serverPlayer.connection.send(new ClientboundEntityEventPacket(serverPlayer, b));
            }
        }
        else if (rule == GameRules.LIMITED_CRAFTING || rule == GameRules.IMMEDIATE_RESPAWN) {
            final ClientboundGameEventPacket.Type type = (rule == GameRules.LIMITED_CRAFTING) ? ClientboundGameEventPacket.LIMITED_CRAFTING : ClientboundGameEventPacket.IMMEDIATE_RESPAWN;
            final ClientboundGameEventPacket clientboundGameEventPacket = new ClientboundGameEventPacket(type, value ? 1.0f : 0.0f);
            serverLevel.players().forEach(serverPlayer1 -> serverPlayer1.connection.send(clientboundGameEventPacket));
        }
        else if (rule == GameRules.LOCATOR_BAR) {
            final ServerWaypointManager waypointManager = serverLevel.getWaypointManager();
            if (value) {
                final List<ServerPlayer> players = serverLevel.players();
                final ServerWaypointManager obj = waypointManager;
                Objects.requireNonNull(obj);
                players.forEach(obj::updatePlayer);
            }
            else {
                waypointManager.breakAllConnections();
            }
        }
        else if (rule == GameRules.SPAWN_MONSTERS) {
            serverLevel.setSpawnSettings(serverLevel.isSpawningMonsters());
        }
    }
    
    public boolean acceptsTransfers() {
        return false;
    }
    
    private void storeChunkIoError(final CrashReport crashReport, final ChunkPos chunkPos, final RegionStorageInfo regionStorageInfo) {
        Util.ioPool().execute(() -> {
            try {
                final Path file = this.getFile("debug");
                FileUtil.createDirectoriesSafe(file);
                final String string = FileUtil.sanitizeName(regionStorageInfo.level());
                final Path path = file.resolve("chunk-" + string + "-" + Util.getFilenameFormattedDateTime() + "-server.txt");
                final FileStore fileStore = Files.getFileStore(file);
                final long usableSpace = fileStore.getUsableSpace();
                if (usableSpace < 8192L) {
                    MinecraftServer.LOGGER.warn("Not storing chunk IO report due to low space on drive {}", fileStore.name());
                }
                else {
                    final CrashReportCategory addCategory;
                    final CrashReportCategory crashReportCategory = addCategory = crashReport.addCategory("Chunk Info");
                    Objects.requireNonNull(regionStorageInfo);
                    final Object name;
                    addCategory.setDetail((String)name, regionStorageInfo::level);
                    crashReportCategory.setDetail("Dimension", () -> regionStorageInfo.dimension().identifier().toString());
                    Objects.requireNonNull(regionStorageInfo);
                    final CrashReportCategory crashReportCategory2;
                    final String name2;
                    crashReportCategory2.setDetail(name2, regionStorageInfo::type);
                    Objects.requireNonNull(chunkPos);
                    final CrashReportCategory crashReportCategory3;
                    final String name3;
                    crashReportCategory3.setDetail(name3, chunkPos::toString);
                    crashReport.saveToFile(path, ReportType.CHUNK_IO_ERROR);
                    MinecraftServer.LOGGER.info("Saved details to {}", crashReport.getSaveFile());
                }
            }
            catch (final Exception var11) {
                MinecraftServer.LOGGER.warn("Failed to store chunk IO exception", var11);
            }
        });
    }
    
    @Override
    public void reportChunkLoadFailure(final Throwable throwable, final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos) {
        MinecraftServer.LOGGER.error("Failed to load chunk {},{}", chunkPos.x, chunkPos.z, throwable);
        this.suppressedExceptions.addEntry("chunk/load", throwable);
        this.storeChunkIoError(CrashReport.forThrowable(throwable, "Chunk load failure"), chunkPos, regionStorageInfo);
    }
    
    @Override
    public void reportChunkSaveFailure(final Throwable throwable, final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos) {
        MinecraftServer.LOGGER.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, throwable);
        this.suppressedExceptions.addEntry("chunk/save", throwable);
        this.storeChunkIoError(CrashReport.forThrowable(throwable, "Chunk save failure"), chunkPos, regionStorageInfo);
    }
    
    public void reportPacketHandlingException(final Throwable throwable, final PacketType<?> packetType) {
        this.suppressedExceptions.addEntry("packet/" + String.valueOf(packetType), throwable);
    }
    
    public PotionBrewing potionBrewing() {
        return this.potionBrewing;
    }
    
    public FuelValues fuelValues() {
        return this.fuelValues;
    }
    
    public ServerLinks serverLinks() {
        return ServerLinks.EMPTY;
    }
    
    protected int pauseWhenEmptySeconds() {
        return 0;
    }
    
    public PacketProcessor packetProcessor() {
        return this.packetProcessor;
    }
    
    public ServerDebugSubscribers debugSubscribers() {
        return this.debugSubscribers;
    }
    
    public boolean isTickPaused() {
        return this.emptyTicks > 0 && this.emptyTicks >= this.pauseWhenEmptySeconds() * 20;
    }
    
    public void addPluginAllowingSleep(final String pluginName, final boolean value) {
        if (!value) {
            this.pluginsBlockingSleep.add(pluginName);
        }
        else {
            this.pluginsBlockingSleep.remove(pluginName);
        }
    }
    
    private void removeDisabledPluginsBlockingSleep() {
        if (this.pluginsBlockingSleep.isEmpty()) {
            return;
        }
        this.pluginsBlockingSleep.removeIf(plugin -> !PaperPluginManagerImpl.getInstance().isPluginEnabled(plugin));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        COMPONENT_LOGGER = ComponentLogger.logger(MinecraftServer.LOGGER.getName());
        OVERLOADED_THRESHOLD_NANOS = 30L * TimeUtil.NANOSECONDS_PER_SECOND / 20L;
        OVERLOADED_WARNING_INTERVAL_NANOS = 10L * TimeUtil.NANOSECONDS_PER_SECOND;
        STATUS_EXPIRE_TIME_NANOS = 5L * TimeUtil.NANOSECONDS_PER_SECOND;
        PREPARE_LEVELS_DEFAULT_DELAY_NANOS = 10L * TimeUtil.NANOSECONDS_PER_MILLISECOND;
        DEMO_SETTINGS = new LevelSettings("Demo World", GameType.SURVIVAL, false, Difficulty.NORMAL, false, new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT);
        ANONYMOUS_PLAYER_PROFILE = new NameAndId(Util.NIL_UUID, "Anonymous Player");
        fatalException = new AtomicReference<RuntimeException>();
        SERVER_INIT = System.nanoTime();
    }
    
    record ReloadableResources(CloseableResourceManager resourceManager, ReloadableServerResources managers) implements AutoCloseable {
        @Override
        public void close() {
            this.resourceManager.close();
        }
    }
    
    record ServerResourcePackInfo(UUID id, String url, String hash, boolean isRequired, net.minecraft.network.chat.Component prompt) {}
    
    static class TimeProfiler
    {
        final long startNanos;
        final int startTick;
        
        TimeProfiler(final long startNanos, final int startTick) {
            this.startNanos = startNanos;
            this.startTick = startTick;
        }
        
        ProfileResults stop(final long endTimeNano, final int endTimeTicks) {
            return new ProfileResults() {
                @Override
                public List<ResultField> getTimes(final String sectionPath) {
                    return Collections.emptyList();
                }
                
                @Override
                public boolean saveResults(final Path path) {
                    return false;
                }
                
                @Override
                public long getStartTimeNano() {
                    return TimeProfiler.this.startNanos;
                }
                
                @Override
                public int getStartTimeTicks() {
                    return TimeProfiler.this.startTick;
                }
                
                @Override
                public long getEndTimeNano() {
                    return endTimeNano;
                }
                
                @Override
                public int getEndTimeTicks() {
                    return endTimeTicks;
                }
                
                @Override
                public String getProfilerResults() {
                    return "";
                }
            };
        }
    }
    
    public static class TickTimes
    {
        private final long[] times;
        
        public TickTimes(final int length) {
            this.times = new long[length];
        }
        
        void add(final int index, final long time) {
            this.times[index % this.times.length] = time;
        }
        
        public long[] getTimes() {
            return this.times.clone();
        }
        
        public double getAverage() {
            long total = 0L;
            for (final long value : this.times) {
                total += value;
            }
            return total / (double)this.times.length * 1.0E-6;
        }
    }
}
