// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.worldupdate.WorldUpgrader;
import net.minecraft.core.RegistryAccess;
import java.util.function.BooleanSupplier;
import com.mojang.datafixers.DataFixer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.flag.FeatureFlags;
import java.io.UncheckedIOException;
import java.nio.file.OpenOption;
import com.mojang.serialization.Lifecycle;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.SuppressForbidden;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelSummary;
import com.mojang.logging.LogUtils;
import java.awt.GraphicsEnvironment;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import java.util.concurrent.Executor;
import com.mojang.serialization.Dynamic;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.concurrent.atomic.AtomicReference;
import com.google.common.io.Files;
import com.google.common.io.FileWriteMode;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import java.io.IOException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.nbt.NbtException;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import java.util.Optional;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.destroystokyo.paper.profile.PaperAuthenticationService;
import java.net.Proxy;
import org.spigotmc.SpigotConfig;
import io.papermc.paper.util.ServerEnvironment;
import org.bukkit.configuration.Configuration;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.file.YamlConfiguration;
import io.papermc.paper.configuration.PaperConfigurations;
import java.io.File;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import java.nio.file.Paths;
import net.minecraft.util.Util;
import io.papermc.paper.plugin.PluginInitializerManager;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.CrashReport;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import io.papermc.paper.util.LogManagerShutdownThread;
import joptsimple.OptionSet;
import org.slf4j.Logger;

public class Main
{
    private static final Logger LOGGER;
    
    @SuppressForbidden(reason = "System.out needed before bootstrap")
    @DontObfuscate
    public static void main(final OptionSet optionSet) {
        LogManagerShutdownThread.hook();
        SharedConstants.tryDetectVersion();
        try {
            final Path path = (Path)optionSet.valueOf("pidFile");
            if (path != null) {
                writePidFile(path);
            }
            CrashReport.preload();
            if (optionSet.has("jfrProfile")) {
                JvmProfiler.INSTANCE.start(Environment.SERVER);
            }
            PluginInitializerManager.load(optionSet);
            Bootstrap.bootStrap();
            Bootstrap.validate();
            Util.startTimerHackThread();
            final Path path2 = Paths.get("server.properties", new String[0]);
            final DedicatedServerSettings dedicatedServerSettings = new DedicatedServerSettings(optionSet);
            dedicatedServerSettings.forceSave();
            RegionFileVersion.configure(dedicatedServerSettings.getProperties().regionFileComression);
            final Path path3 = Paths.get("eula.txt", new String[0]);
            final Eula eula = new Eula(path3);
            final YamlConfiguration bukkitConfiguration = PaperConfigurations.loadLegacyConfigFile((File)optionSet.valueOf("bukkit-settings"));
            final YamlConfiguration spigotConfiguration = PaperConfigurations.loadLegacyConfigFile((File)optionSet.valueOf("spigot-settings"));
            if (optionSet.has("initSettings")) {
                final File configFile = (File)optionSet.valueOf("bukkit-settings");
                final YamlConfiguration configuration = YamlConfiguration.loadConfiguration(configFile);
                configuration.options().copyDefaults(true);
                configuration.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/bukkit.yml"), StandardCharsets.UTF_8)));
                configuration.save(configFile);
                final File commandFile = (File)optionSet.valueOf("commands-settings");
                final YamlConfiguration commandsConfiguration = YamlConfiguration.loadConfiguration(commandFile);
                commandsConfiguration.options().copyDefaults(true);
                commandsConfiguration.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(Main.class.getClassLoader().getResourceAsStream("configurations/commands.yml"), StandardCharsets.UTF_8)));
                commandsConfiguration.save(commandFile);
                Main.LOGGER.info("Initialized '{}' and '{}'", path2.toAbsolutePath(), path3.toAbsolutePath());
                return;
            }
            final boolean eulaAgreed = Boolean.getBoolean("com.mojang.eula.agree");
            if (eulaAgreed) {
                Main.LOGGER.error("You have used the Spigot command line EULA agreement flag.");
                Main.LOGGER.error("By using this setting you are indicating your agreement to Mojang's EULA (https://aka.ms/MinecraftEULA).");
                Main.LOGGER.error("If you do not agree to the above EULA please stop your server and remove this flag immediately.");
            }
            if (!eula.hasAgreedToEULA() && !eulaAgreed) {
                Main.LOGGER.info("You need to agree to the EULA in order to run the server. Go to eula.txt for more info.");
                return;
            }
            final String awtException = ServerEnvironment.awtDependencyCheck();
            if (awtException != null) {
                Main.LOGGER.error("You are using a headless JRE distribution.");
                Main.LOGGER.error("This distribution is missing certain graphic libraries that the Minecraft server needs to function.");
                Main.LOGGER.error("For instructions on how to install the non-headless JRE, see https://docs.papermc.io/misc/java-install");
                Main.LOGGER.error("");
                Main.LOGGER.error(awtException);
                return;
            }
            SpigotConfig.disabledAdvancements = spigotConfiguration.getStringList("advancements.disabled");
            File userCacheFile = new File("usercache.json");
            File file;
            if (optionSet.has("universe")) {
                file = (File)optionSet.valueOf("universe");
                userCacheFile = new File(file, "usercache.json");
            }
            else {
                file = new File(bukkitConfiguration.getString("settings.world-container", "."));
            }
            final Services services = Services.create(new PaperAuthenticationService(Proxy.NO_PROXY), file, userCacheFile, optionSet);
            final String string = Optional.ofNullable(optionSet.valueOf("world")).orElse(dedicatedServerSettings.getProperties().levelName);
            final LevelStorageSource levelStorageSource = LevelStorageSource.createDefault(file.toPath());
            final LevelStorageSource.LevelStorageAccess levelStorageAccess = levelStorageSource.validateAndCreateAccess(string, LevelStem.OVERWORLD);
            Dynamic<?> dataTag;
            if (levelStorageAccess.hasWorldData()) {
                LevelSummary summary;
                try {
                    dataTag = levelStorageAccess.getDataTag();
                    summary = levelStorageAccess.getSummary(dataTag);
                }
                catch (final NbtException | ReportedNbtException | IOException var41) {
                    final LevelStorageSource.LevelDirectory levelDirectory = levelStorageAccess.getLevelDirectory();
                    Main.LOGGER.warn("Failed to load world data from {}", levelDirectory.dataFile(), var41);
                    Main.LOGGER.info("Attempting to use fallback");
                    try {
                        dataTag = levelStorageAccess.getDataTagFallback();
                        summary = levelStorageAccess.getSummary(dataTag);
                    }
                    catch (final NbtException | ReportedNbtException | IOException var42) {
                        Main.LOGGER.error("Failed to load world data from {}", levelDirectory.oldDataFile(), var42);
                        Main.LOGGER.error("Failed to load world data from {} and {}. World files may be corrupted. Shutting down.", levelDirectory.dataFile(), levelDirectory.oldDataFile());
                        return;
                    }
                    levelStorageAccess.restoreLevelDataFromOld();
                }
                if (summary.requiresManualConversion()) {
                    Main.LOGGER.info("This world must be opened in an older version (like 1.6.4) to be safely converted");
                    return;
                }
                if (!summary.isCompatible()) {
                    Main.LOGGER.info("This world was created by an incompatible version.");
                    return;
                }
            }
            else {
                dataTag = null;
            }
            final Dynamic<?> dynamic = dataTag;
            final boolean hasOptionSpec = optionSet.has("safeMode");
            if (hasOptionSpec) {
                Main.LOGGER.warn("Safe mode active, only vanilla datapack will be loaded");
            }
            final PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);
            final File bukkitDataPackFolder = new File(levelStorageAccess.getLevelPath(LevelResource.DATAPACK_DIR).toFile(), "bukkit");
            if (!bukkitDataPackFolder.exists()) {
                bukkitDataPackFolder.mkdirs();
            }
            final File mcMeta = new File(bukkitDataPackFolder, "pack.mcmeta");
            try {
                final int major = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).major();
                final int minor = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).minor();
                Files.asCharSink(mcMeta, StandardCharsets.UTF_8, new FileWriteMode[0]).write("""
                                                                                             {
                                                                                                 "pack": {
                                                                                                     "description": "Data pack for resources provided by Bukkit plugins",
                                                                                                     "min_format": [%d, %d],
                                                                                                     "max_format": [%d, %d]
                                                                                                 }
                                                                                             }
                                                                                             """.formatted(major, minor, major, minor));
            }
            catch (final IOException ex) {
                throw new RuntimeException("Could not initialize Bukkit datapack", ex);
            }
            final AtomicReference<WorldLoader.DataLoadContext> worldLoader = new AtomicReference<WorldLoader.DataLoadContext>();
            WorldStem worldStem;
            try {
                final WorldLoader.InitConfig initConfig = loadOrCreateConfig(dedicatedServerSettings.getProperties(), dynamic, hasOptionSpec, packRepository);
                worldStem = Util.blockUntilDone(executor -> WorldLoader.load(initConfig, context -> {
                    worldLoader.set(context);
                    final Registry<LevelStem> registry = context.datapackDimensions().lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM);
                    if (dynamic != null) {
                        final LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(dynamic, context.dataConfiguration(), registry, context.datapackWorldgen());
                        return (WorldLoader.DataLoadOutput<WorldData>)new WorldLoader.DataLoadOutput(levelDataAndDimensions.worldData(), levelDataAndDimensions.dimensions().dimensionsRegistryAccess());
                    }
                    else {
                        Main.LOGGER.info("No existing world data, creating new world");
                        return createNewWorldData(dedicatedServerSettings, context, registry, optionSet.has("demo"), optionSet.has("bonusChest"));
                    }
                }, WorldStem::new, Util.backgroundExecutor(), executor)).get();
            }
            catch (final Exception var43) {
                Main.LOGGER.warn("Failed to load datapacks, can't proceed with server load. You can either fix your datapacks or reset to vanilla with --safeMode", var43);
                return;
            }
            Class.forName(VillagerTrades.class.getName());
            final DedicatedServer dedicatedServer = MinecraftServer.spin(thread1 -> {
                final DedicatedServer dedicatedServer2 = new DedicatedServer(optionSet, worldLoader.get(), thread1, levelStorageAccess, packRepository, worldStem, dedicatedServerSettings, DataFixers.getDataFixer(), services);
                if (optionSet.has("serverId")) {
                    dedicatedServer2.setId((String)optionSet.valueOf("serverId"));
                }
                dedicatedServer2.setDemo(optionSet.has("demo"));
                final boolean flag = !optionSet.has("nogui") && !optionSet.nonOptionArguments().contains("nogui");
                if (flag && !GraphicsEnvironment.isHeadless()) {
                    dedicatedServer2.showGui();
                }
                if (optionSet.has("port")) {
                    final int port = (int)optionSet.valueOf("port");
                    if (port > 0) {
                        dedicatedServer2.setPort(port);
                    }
                }
                return dedicatedServer2;
            });
        }
        catch (final Throwable var44) {
            Main.LOGGER.error(LogUtils.FATAL_MARKER, "Failed to start the minecraft server", var44);
        }
    }
    
    public static WorldLoader.DataLoadOutput<WorldData> createNewWorldData(final DedicatedServerSettings settings, final WorldLoader.DataLoadContext context, final Registry<LevelStem> stemRegistry, final boolean demo, final boolean generateBonusChest) {
        LevelSettings levelSettings;
        WorldOptions worldOptions;
        WorldDimensions worldDimensions;
        if (demo) {
            levelSettings = MinecraftServer.DEMO_SETTINGS;
            worldOptions = WorldOptions.DEMO_OPTIONS;
            worldDimensions = WorldPresets.createNormalWorldDimensions(context.datapackWorldgen());
        }
        else {
            final DedicatedServerProperties properties = settings.getProperties();
            levelSettings = new LevelSettings(properties.levelName, properties.gameMode.get(), properties.hardcore, properties.difficulty.get(), false, new GameRules(context.dataConfiguration().enabledFeatures()), context.dataConfiguration());
            worldOptions = (generateBonusChest ? properties.worldOptions.withBonusChest(true) : properties.worldOptions);
            worldDimensions = properties.createDimensions(context.datapackWorldgen());
        }
        final WorldDimensions.Complete complete = worldDimensions.bake(stemRegistry);
        final Lifecycle lifecycle = complete.lifecycle().add(context.datapackWorldgen().allRegistriesLifecycle());
        return new WorldLoader.DataLoadOutput<WorldData>(new PrimaryLevelData(levelSettings, worldOptions, complete.specialWorldProperty(), lifecycle), complete.dimensionsRegistryAccess());
    }
    
    private static void writePidFile(final Path path) {
        try {
            final long l = ProcessHandle.current().pid();
            java.nio.file.Files.writeString(path, Long.toString(l), new OpenOption[0]);
        }
        catch (final IOException var3) {
            throw new UncheckedIOException(var3);
        }
    }
    
    private static WorldLoader.InitConfig loadOrCreateConfig(final DedicatedServerProperties dedicatedServerProperties, final Dynamic<?> dynamic, final boolean safeMode, final PackRepository packRepository) {
        boolean flag;
        WorldDataConfiguration worldDataConfiguration;
        if (dynamic != null) {
            final WorldDataConfiguration dataConfig = LevelStorageSource.readDataConfig(dynamic);
            flag = false;
            worldDataConfiguration = dataConfig;
        }
        else {
            flag = true;
            worldDataConfiguration = new WorldDataConfiguration(dedicatedServerProperties.initialDataPackConfiguration, FeatureFlags.DEFAULT_FLAGS);
        }
        final WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, worldDataConfiguration, safeMode, flag);
        return new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.DEDICATED, dedicatedServerProperties.functionPermissions);
    }
    
    public static void forceUpgrade(final LevelStorageSource.LevelStorageAccess levelStorage, final WorldData worldData, final DataFixer dataFixer, final boolean eraseCache, final BooleanSupplier running, final RegistryAccess registryAccess, final boolean recreateRegionFiles) {
        Main.LOGGER.info("Forcing world upgrade! {}", levelStorage.getLevelId());
        try (final WorldUpgrader worldUpgrader = new WorldUpgrader(levelStorage, dataFixer, worldData, registryAccess, eraseCache, recreateRegionFiles)) {
            Component component = null;
            while (!worldUpgrader.isFinished()) {
                final Component status = worldUpgrader.getStatus();
                if (component != status) {
                    component = status;
                    Main.LOGGER.info(worldUpgrader.getStatus().getString());
                }
                final int totalChunks = worldUpgrader.getTotalChunks();
                if (totalChunks > 0) {
                    final int i = worldUpgrader.getConverted() + worldUpgrader.getSkipped();
                    Main.LOGGER.info("{}% completed ({} / {} chunks)...", Mth.floor(i / (float)totalChunks * 100.0f), i, totalChunks);
                }
                if (!running.getAsBoolean()) {
                    worldUpgrader.cancel();
                }
                else {
                    try {
                        Thread.sleep(1000L);
                    }
                    catch (final InterruptedException ex) {}
                }
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
