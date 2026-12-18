// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.server.players.UserNameToIdResolver;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.ServicesKeySet;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.players.NameAndId;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.core.BlockPos;
import net.minecraft.ReportType;
import net.minecraft.CrashReport;
import net.minecraft.SystemReport;
import net.minecraft.util.debugchart.SampleLogger;
import java.util.function.Consumer;
import java.util.function.BooleanSupplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import com.mojang.brigadier.StringReader;
import net.minecraft.core.RegistryAccess;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.GizmoCollector;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.notifications.EmptyNotificationService;
import net.minecraft.server.level.progress.LevelLoadListener;
import joptsimple.OptionSet;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.util.datafix.DataFixers;
import java.net.Proxy;
import net.minecraft.world.level.levelgen.WorldDimensions;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.MappedRegistry;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.WorldStem;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.commands.Commands;
import net.minecraft.server.WorldLoader;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.DataPackConfig;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.levelgen.WorldOptions;
import com.google.common.base.Stopwatch;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.server.Services;
import org.slf4j.Logger;
import net.minecraft.server.MinecraftServer;

public class GameTestServer extends MinecraftServer
{
    private static final Logger LOGGER;
    private static final int PROGRESS_REPORT_INTERVAL = 20;
    private static final int TEST_POSITION_RANGE = 14999992;
    private static final Services NO_SERVICES;
    private static final FeatureFlagSet ENABLED_FEATURES;
    private final LocalSampleLogger sampleLogger;
    private final Optional<String> testSelection;
    private final boolean verify;
    private List<GameTestBatch> testBatches;
    private final Stopwatch stopwatch;
    private static final WorldOptions WORLD_OPTIONS;
    private MultipleTestTracker testTracker;
    
    public static GameTestServer create(final Thread serverThread, final LevelStorageSource.LevelStorageAccess storageSource, final PackRepository packRepository, final Optional<String> testSelection, final boolean verify) {
        packRepository.reload();
        final ArrayList<String> list = new ArrayList<String>(packRepository.getAvailableIds());
        list.remove("vanilla");
        list.addFirst("vanilla");
        final WorldDataConfiguration worldDataConfiguration = new WorldDataConfiguration(new DataPackConfig(list, List.of()), GameTestServer.ENABLED_FEATURES);
        final LevelSettings levelSettings = new LevelSettings("Test Level", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(GameTestServer.ENABLED_FEATURES), worldDataConfiguration);
        final WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, worldDataConfiguration, false, true);
        final WorldLoader.InitConfig initConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.DEDICATED, LevelBasedPermissionSet.OWNER);
        try {
            GameTestServer.LOGGER.debug("Starting resource loading");
            final Stopwatch stopwatch = Stopwatch.createStarted();
            final WorldStem worldStem = Util.blockUntilDone(executor -> WorldLoader.load(initConfig, context -> {
                final Registry<LevelStem> frozen = new MappedRegistry<LevelStem>(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
                final WorldDimensions.Complete complete = context.datapackWorldgen().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions().bake(frozen);
                new WorldLoader.DataLoadOutput(new PrimaryLevelData(levelSettings, GameTestServer.WORLD_OPTIONS, complete.specialWorldProperty(), complete.lifecycle()), complete.dimensionsRegistryAccess());
                return;
            }, WorldStem::new, Util.backgroundExecutor(), executor)).get();
            stopwatch.stop();
            GameTestServer.LOGGER.debug("Finished resource loading after {} ms", (Object)stopwatch.elapsed(TimeUnit.MILLISECONDS));
            return new GameTestServer(serverThread, storageSource, packRepository, worldStem, testSelection, verify);
        }
        catch (final Exception var12) {
            GameTestServer.LOGGER.warn("Failed to load vanilla datapack, bit oops", var12);
            System.exit(-1);
            throw new IllegalStateException();
        }
    }
    
    private GameTestServer(final Thread serverThread, final LevelStorageSource.LevelStorageAccess storageSource, final PackRepository packRepository, final WorldStem worldStem, final Optional<String> testSelection, final boolean verify) {
        super(null, null, serverThread, storageSource, packRepository, worldStem, Proxy.NO_PROXY, DataFixers.getDataFixer(), GameTestServer.NO_SERVICES, LoggingLevelLoadListener.forDedicatedServer());
        this.sampleLogger = new LocalSampleLogger(4);
        this.testBatches = new ArrayList<GameTestBatch>();
        this.stopwatch = Stopwatch.createUnstarted();
        this.testSelection = testSelection;
        this.verify = verify;
    }
    
    public boolean initServer() {
        this.setPlayerList(new PlayerList(this, this, this.registries(), super.playerDataStorage, new EmptyNotificationService()) {
            @Override
            public void loadAndSaveFiles() {
                throw new UnsupportedOperationException("Should not be called in a GameTestServer");
            }
        });
        this.initPostWorld();
        Gizmos.withCollector(GizmoCollector.NOOP);
        this.loadLevel("blah");
        final ServerLevel serverLevel = this.overworld();
        this.testBatches = this.evaluateTestsToRun(serverLevel);
        GameTestServer.LOGGER.info("Started game test server");
        return true;
    }
    
    private List<GameTestBatch> evaluateTestsToRun(final ServerLevel level) {
        final Registry<GameTestInstance> registry = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends GameTestInstance>>)Registries.TEST_INSTANCE);
        Collection<Holder.Reference<GameTestInstance>> collection;
        GameTestBatchFactory.TestDecorator testDecorator;
        if (this.testSelection.isPresent()) {
            collection = getTestsForSelection(level.registryAccess(), this.testSelection.get()).filter(reference -> !reference.value().manualOnly()).toList();
            if (this.verify) {
                testDecorator = GameTestServer::rotateAndMultiply;
                GameTestServer.LOGGER.info("Verify requested. Will run each test that matches {} {} times", this.testSelection.get(), 100 * Rotation.values().length);
            }
            else {
                testDecorator = GameTestBatchFactory.DIRECT;
                GameTestServer.LOGGER.info("Will run tests matching {} ({} tests)", this.testSelection.get(), collection.size());
            }
        }
        else {
            collection = (Collection<Holder.Reference<GameTestInstance>>)registry.listElements().filter(reference -> !reference.value().manualOnly()).toList();
            testDecorator = GameTestBatchFactory.DIRECT;
        }
        return GameTestBatchFactory.divideIntoBatches(collection, testDecorator, level);
    }
    
    private static Stream<GameTestInfo> rotateAndMultiply(final Holder.Reference<GameTestInstance> test, final ServerLevel level) {
        final Stream.Builder<GameTestInfo> builder = Stream.builder();
        for (final Rotation rotation : Rotation.values()) {
            for (int i = 0; i < 100; ++i) {
                builder.add(new GameTestInfo(test, rotation, level, RetryOptions.noRetries()));
            }
        }
        return builder.build();
    }
    
    public static Stream<Holder.Reference<GameTestInstance>> getTestsForSelection(final RegistryAccess registries, final String selection) {
        return (Stream<Holder.Reference<GameTestInstance>>)ResourceSelectorArgument.parse(new StringReader(selection), (HolderLookup<Object>)registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TEST_INSTANCE)).stream();
    }
    
    @Override
    public void tickServer(final BooleanSupplier hasTimeLeft) {
        super.tickServer(hasTimeLeft);
        final ServerLevel serverLevel = this.overworld();
        if (!this.haveTestsStarted()) {
            this.startTests(serverLevel);
        }
        if (serverLevel.getGameTime() % 20L == 0L) {
            GameTestServer.LOGGER.info(this.testTracker.getProgressBar());
        }
        if (this.testTracker.isDone()) {
            this.halt(false);
            GameTestServer.LOGGER.info(this.testTracker.getProgressBar());
            GlobalTestReporter.finish();
            GameTestServer.LOGGER.info("========= {} GAME TESTS COMPLETE IN {} ======================", (Object)this.testTracker.getTotalCount(), this.stopwatch.stop());
            if (this.testTracker.hasFailedRequired()) {
                GameTestServer.LOGGER.info("{} required tests failed :(", (Object)this.testTracker.getFailedRequiredCount());
                this.testTracker.getFailedRequired().forEach(GameTestServer::logFailedTest);
            }
            else {
                GameTestServer.LOGGER.info("All {} required tests passed :)", (Object)this.testTracker.getTotalCount());
            }
            if (this.testTracker.hasFailedOptional()) {
                GameTestServer.LOGGER.info("{} optional tests failed", (Object)this.testTracker.getFailedOptionalCount());
                this.testTracker.getFailedOptional().forEach(GameTestServer::logFailedTest);
            }
            GameTestServer.LOGGER.info("====================================================");
        }
    }
    
    private static void logFailedTest(final GameTestInfo info) {
        if (info.getRotation() != Rotation.NONE) {
            GameTestServer.LOGGER.info("   - {} with rotation {}: {}", info.id(), info.getRotation().getSerializedName(), info.getError().getDescription().getString());
        }
        else {
            GameTestServer.LOGGER.info("   - {}: {}", info.id(), info.getError().getDescription().getString());
        }
    }
    
    public SampleLogger getTickTimeLogger() {
        return this.sampleLogger;
    }
    
    @Override
    public boolean isTickTimeLoggingEnabled() {
        return false;
    }
    
    public void waitUntilNextTick() {
        this.runAllTasks();
    }
    
    @Override
    public SystemReport fillServerSystemReport(final SystemReport report) {
        report.setDetail("Type", "Game test server");
        return report;
    }
    
    @Override
    public void onServerExit() {
        super.onServerExit();
        GameTestServer.LOGGER.info("Game test server shutting down");
        System.exit((this.testTracker != null) ? this.testTracker.getFailedRequiredCount() : -1);
    }
    
    @Override
    public void onServerCrash(final CrashReport report) {
        super.onServerCrash(report);
        GameTestServer.LOGGER.error("Game test server crashed\n{}", report.getFriendlyReport(ReportType.CRASH));
        System.exit(1);
    }
    
    private void startTests(final ServerLevel level) {
        final BlockPos blockPos = new BlockPos(level.random.nextIntBetweenInclusive(-14999992, 14999992), -59, level.random.nextIntBetweenInclusive(-14999992, 14999992));
        level.setRespawnData(LevelData.RespawnData.of(level.dimension(), blockPos, 0.0f, 0.0f));
        final GameTestRunner gameTestRunner = GameTestRunner.Builder.fromBatches(this.testBatches, level).newStructureSpawner(new StructureGridSpawner(blockPos, 8, false)).build();
        final Collection<GameTestInfo> testInfos = gameTestRunner.getTestInfos();
        this.testTracker = new MultipleTestTracker(testInfos);
        GameTestServer.LOGGER.info("{} tests are now running at position {}!", (Object)this.testTracker.getTotalCount(), blockPos.toShortString());
        this.stopwatch.reset();
        this.stopwatch.start();
        gameTestRunner.start();
    }
    
    private boolean haveTestsStarted() {
        return this.testTracker != null;
    }
    
    @Override
    public boolean isHardcore() {
        return false;
    }
    
    @Override
    public LevelBasedPermissionSet operatorUserPermissions() {
        return LevelBasedPermissionSet.ALL;
    }
    
    @Override
    public PermissionSet getFunctionCompilationPermissions() {
        return LevelBasedPermissionSet.OWNER;
    }
    
    @Override
    public boolean shouldRconBroadcast() {
        return false;
    }
    
    @Override
    public boolean isDedicatedServer() {
        return false;
    }
    
    @Override
    public int getRateLimitPacketsPerSecond() {
        return 0;
    }
    
    @Override
    public boolean useNativeTransport() {
        return false;
    }
    
    @Override
    public boolean isPublished() {
        return false;
    }
    
    @Override
    public boolean shouldInformAdmins() {
        return false;
    }
    
    @Override
    public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public boolean isSingleplayerOwner(final NameAndId nameAndId) {
        return false;
    }
    
    @Override
    public int getMaxPlayers() {
        return 1;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        NO_SERVICES = new Services(null, ServicesKeySet.EMPTY, null, new MockUserNameToIdResolver(), new MockProfileResolver());
        ENABLED_FEATURES = FeatureFlags.REGISTRY.allFlags().subtract(FeatureFlagSet.of(FeatureFlags.REDSTONE_EXPERIMENTS, FeatureFlags.MINECART_IMPROVEMENTS));
        WORLD_OPTIONS = new WorldOptions(0L, false, false);
    }
    
    static class MockProfileResolver implements ProfileResolver
    {
        @Override
        public Optional<GameProfile> fetchByName(final String name) {
            return Optional.empty();
        }
        
        @Override
        public Optional<GameProfile> fetchById(final UUID id) {
            return Optional.empty();
        }
    }
    
    static class MockUserNameToIdResolver implements UserNameToIdResolver
    {
        private final Set<NameAndId> savedIds;
        
        MockUserNameToIdResolver() {
            this.savedIds = new HashSet<NameAndId>();
        }
        
        @Override
        public void add(final NameAndId nameAndId) {
            this.savedIds.add(nameAndId);
        }
        
        @Override
        public Optional<NameAndId> get(final String name) {
            return this.savedIds.stream().filter(nameAndId -> nameAndId.name().equals(name)).findFirst().or(() -> Optional.of(NameAndId.createOffline(name)));
        }
        
        @Override
        public Optional<NameAndId> get(final UUID uuid) {
            return this.savedIds.stream().filter(nameAndId -> nameAndId.id().equals(uuid)).findFirst();
        }
        
        @Override
        public void resolveOfflineUsers(final boolean resolveOfflineUsers) {
        }
        
        @Override
        public void save() {
        }
        
        @Override
        public void save(final boolean async) {
        }
        
        @Override
        public NameAndId getIfCached(final String name) {
            return this.get(name).orElse(null);
        }
    }
}
