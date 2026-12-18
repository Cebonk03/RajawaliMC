// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dedicated;

import com.mojang.logging.LogUtils;
import java.net.URI;
import java.util.List;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debug.DebugSubscriptions;
import java.util.Optional;
import net.minecraft.world.level.GameType;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import org.bukkit.event.server.RemoteServerCommandEvent;
import net.minecraft.server.rcon.RconConsoleSource;
import org.bukkit.plugin.Plugin;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.util.netty.NettyTransportType;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.event.Event;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.command.CommandSender;
import com.google.gson.JsonElement;
import ca.spottedleaf.moonrise.common.util.JsonUtil;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.commands.CommandSourceStack;
import java.io.Writer;
import java.nio.file.OpenOption;
import net.minecraft.SystemReport;
import net.minecraft.world.Difficulty;
import net.minecraft.util.TimeUtil;
import java.util.function.BooleanSupplier;
import com.destroystokyo.paper.event.server.WhitelistToggleEvent;
import java.net.SocketAddress;
import purpur.command.BossBarTask;
import net.minecraft.util.monitoring.jmx.MinecraftServerStatistics;
import com.universeprojects.util.thread.Threads;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.util.Util;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.server.players.OldUsersConverter;
import org.bukkit.plugin.PluginLoadOrder;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import io.netty.channel.unix.DomainSocketAddress;
import io.papermc.paper.configuration.GlobalConfiguration;
import io.netty.channel.epoll.Epoll;
import purpur.PurpurConfig;
import com.universeprojects.settings.SettingUpdater;
import com.universeprojects.command.UniverseCommand;
import com.destroystokyo.paper.VersionHistoryManager;
import com.destroystokyo.paper.Metrics;
import org.bukkit.Server;
import io.papermc.paper.command.PaperCommands;
import org.spigotmc.WatchdogThread;
import com.universeprojects.registry.RegistryManager;
import net.minecraft.core.RegistryAccess;
import io.papermc.paper.util.ObfHelper;
import org.spigotmc.SpigotConfig;
import java.io.File;
import net.minecraft.server.players.PlayerList;
import io.papermc.paper.util.ServerEnvironment;
import net.minecraft.SharedConstants;
import net.minecraft.DefaultUncaughtExceptionHandler;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.io.IoBuilder;
import org.apache.logging.log4j.LogManager;
import java.util.logging.Handler;
import org.bukkit.craftbukkit.util.ForwardLogHandler;
import com.destroystokyo.paper.console.PaperConsole;
import org.bukkit.craftbukkit.Main;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.server.jsonrpc.JsonRpcNotificationService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.security.AuthenticationHandler;
import com.google.common.net.HostAndPort;
import net.minecraft.server.jsonrpc.security.SecurityConfig;
import net.minecraft.server.jsonrpc.security.JsonRpcSslContextProvider;
import io.netty.handler.ssl.SslContext;
import java.util.Iterator;
import java.util.stream.Stream;
import java.io.IOException;
import net.minecraft.util.StringUtil;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import com.google.common.collect.ImmutableMap;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import java.net.Proxy;
import net.minecraft.server.Services;
import com.mojang.datafixers.DataFixer;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.server.WorldLoader;
import joptsimple.OptionSet;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.jsonrpc.ManagementServer;
import java.util.Map;
import net.minecraft.server.ServerLinks;
import net.minecraft.util.debugchart.RemoteSampleLogger;
import net.minecraft.server.network.ServerTextFilter;
import net.minecraft.server.gui.MinecraftServerGui;
import net.minecraft.server.rcon.thread.RconThread;
import net.minecraft.server.rcon.thread.QueryThreadGs4;
import net.minecraft.server.ConsoleInput;
import java.util.Queue;
import org.slf4j.Logger;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.MinecraftServer;

public class DedicatedServer extends MinecraftServer implements ServerInterface
{
    static final Logger LOGGER;
    private static final int CONVERSION_RETRY_DELAY_MS = 5000;
    private static final int CONVERSION_RETRIES = 2;
    private final Queue<ConsoleInput> serverCommandQueue;
    private QueryThreadGs4 queryThreadGs4;
    private RconThread rconThread;
    public DedicatedServerSettings settings;
    private MinecraftServerGui gui;
    private final ServerTextFilter serverTextFilter;
    private RemoteSampleLogger tickTimeLogger;
    private boolean isTickTimeLoggingEnabled;
    public ServerLinks serverLinks;
    private final Map<String, String> codeOfConductTexts;
    private ManagementServer jsonRpcServer;
    private long lastHeartbeat;
    private static final AtomicInteger ASYNC_DEBUG_CHUNKS_COUNT;
    
    public DedicatedServer(final OptionSet options, final WorldLoader.DataLoadContext worldLoader, final Thread serverThread, final LevelStorageSource.LevelStorageAccess storageSource, final PackRepository packRepository, final WorldStem worldStem, final DedicatedServerSettings settings, final DataFixer fixerUpper, final Services services) {
        super(options, worldLoader, serverThread, storageSource, packRepository, worldStem, Proxy.NO_PROXY, fixerUpper, services, LoggingLevelLoadListener.forDedicatedServer());
        this.serverCommandQueue = new ConcurrentLinkedQueue<ConsoleInput>();
        this.settings = settings;
        this.setMotd(settings.getProperties().motd.get());
        this.serverTextFilter = ServerTextFilter.createFromConfig(settings.getProperties());
        this.serverLinks = createServerLinks(settings);
        if (settings.getProperties().codeOfConduct) {
            this.codeOfConductTexts = readCodeOfConducts();
        }
        else {
            this.codeOfConductTexts = Map.of();
        }
    }
    
    private static Map<String, String> readCodeOfConducts() {
        final Path path = Path.of("codeofconduct", new String[0]);
        if (!Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalArgumentException("Code of Conduct folder does not exist: " + String.valueOf(path));
        }
        try {
            final ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
            try (final Stream<Path> stream = Files.list(path)) {
                for (final Path path2 : stream.toList()) {
                    final String string = path2.getFileName().toString();
                    if (string.endsWith(".txt")) {
                        final String string2 = string.substring(0, string.length() - 4).toLowerCase(Locale.ROOT);
                        if (!path2.toRealPath(new LinkOption[0]).getParent().equals(path.toAbsolutePath())) {
                            throw new IllegalArgumentException("Failed to read Code of Conduct file \"" + string + "\" because it links to a file outside the allowed directory");
                        }
                        try {
                            final String string3 = String.join("\n", Files.readAllLines(path2, StandardCharsets.UTF_8));
                            builder.put(string2, StringUtil.stripColor(string3));
                        }
                        catch (final IOException var9) {
                            throw new IllegalArgumentException("Failed to read Code of Conduct file " + string, (Throwable)var9);
                        }
                    }
                }
            }
            return builder.build();
        }
        catch (final IOException var10) {
            throw new IllegalArgumentException("Failed to read Code of Conduct folder", var10);
        }
    }
    
    private SslContext createSslContext() {
        try {
            return JsonRpcSslContextProvider.createFrom(this.getProperties().managementServerTlsKeystore, this.getProperties().managementServerTlsKeystorePassword);
        }
        catch (final Exception var2) {
            JsonRpcSslContextProvider.printInstructions();
            throw new IllegalStateException("Failed to configure TLS for the server management protocol", var2);
        }
    }
    
    public boolean initServer() throws IOException {
        final int i = this.getProperties().managementServerPort;
        if (this.getProperties().managementServerEnabled) {
            final String string = this.settings.getProperties().managementServerSecret;
            if (!SecurityConfig.isValid(string)) {
                throw new IllegalStateException("Invalid management server secret, must be 40 alphanumeric characters");
            }
            final String string2 = this.getProperties().managementServerHost;
            final HostAndPort hostAndPort = HostAndPort.fromParts(string2, i);
            final SecurityConfig securityConfig = new SecurityConfig(string);
            final String string3 = this.getProperties().managementServerAllowedOrigins;
            final AuthenticationHandler authenticationHandler = new AuthenticationHandler(securityConfig, string3);
            DedicatedServer.LOGGER.info("Starting json RPC server on {}", hostAndPort);
            this.jsonRpcServer = new ManagementServer(hostAndPort, authenticationHandler);
            final MinecraftApi minecraftApi = MinecraftApi.of(this);
            minecraftApi.notificationManager().registerService(new JsonRpcNotificationService(minecraftApi, this.jsonRpcServer));
            if (this.getProperties().managementServerTlsEnabled) {
                final SslContext sslContext = this.createSslContext();
                this.jsonRpcServer.startWithTls(minecraftApi, sslContext);
            }
            else {
                this.jsonRpcServer.startWithoutTls(minecraftApi);
            }
        }
        final Thread thread = new Thread("Server console handler") {
            @Override
            public void run() {
                if (!Main.useConsole) {
                    return;
                }
                new PaperConsole(DedicatedServer.this).start();
            }
        };
        final java.util.logging.Logger global = java.util.logging.Logger.getLogger("");
        global.setUseParentHandlers(false);
        for (final Handler handler : global.getHandlers()) {
            global.removeHandler(handler);
        }
        global.addHandler(new ForwardLogHandler());
        final org.apache.logging.log4j.Logger logger = LogManager.getRootLogger();
        System.setOut(IoBuilder.forLogger(logger).setLevel(Level.INFO).buildPrintStream());
        System.setErr(IoBuilder.forLogger(logger).setLevel(Level.WARN).buildPrintStream());
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(DedicatedServer.LOGGER));
        DedicatedServer.LOGGER.info("Starting minecraft server version {}", SharedConstants.getCurrentVersion().name());
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            DedicatedServer.LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }
        if (ServerEnvironment.userIsRootOrAdmin()) {
            DedicatedServer.LOGGER.warn("****************************");
            DedicatedServer.LOGGER.warn("YOU ARE RUNNING THIS SERVER AS AN ADMINISTRATIVE OR ROOT USER. THIS IS NOT ADVISED.");
            DedicatedServer.LOGGER.warn("YOU ARE OPENING YOURSELF UP TO POTENTIAL RISKS WHEN DOING THIS.");
            DedicatedServer.LOGGER.warn("FOR MORE INFORMATION, SEE https://madelinemiller.dev/blog/root-minecraft-server/");
            DedicatedServer.LOGGER.warn("****************************");
        }
        DedicatedServer.LOGGER.info("Loading properties");
        final DedicatedServerProperties properties = this.settings.getProperties();
        if (this.isSingleplayer()) {
            this.setLocalIp("127.0.0.1");
        }
        else {
            this.setUsesAuthentication(properties.onlineMode);
            this.setPreventProxyConnections(properties.preventProxyConnections);
            this.setLocalIp(properties.serverIp);
        }
        this.setPlayerList(new DedicatedPlayerList(this, this.registries(), super.playerDataStorage));
        SpigotConfig.init((File)super.options.valueOf("spigot-settings"));
        SpigotConfig.registerCommands();
        ObfHelper.INSTANCE.getClass();
        super.paperConfigurations.initializeGlobalConfiguration(this.registryAccess());
        super.paperConfigurations.initializeWorldDefaultsConfiguration(this.registryAccess());
        RegistryManager.bootStrap();
        super.server.spark.enableEarlyIfRequested();
        if (this.convertOldUsers()) {
            this.services().nameToIdCache().save(false);
        }
        this.getPlayerList().loadAndSaveFiles();
        WatchdogThread.doStart(SpigotConfig.timeoutTime, SpigotConfig.restartOnCrash);
        thread.start();
        PaperCommands.registerCommands(this);
        super.server.spark.registerCommandBeforePlugins(super.server);
        Metrics.PaperMetrics.startMetrics();
        VersionHistoryManager.INSTANCE.getClass();
        UniverseCommand.init();
        SettingUpdater.runUpdate();
        try {
            PurpurConfig.init((File)super.options.valueOf("purpur-settings"));
        }
        catch (final Exception e) {
            DedicatedServer.LOGGER.error("Unable to load server configuration", e);
            return false;
        }
        PurpurConfig.registerCommands();
        DedicatedServer.LOGGER.info("Default game type: {}", properties.gameMode.get());
        SocketAddress bindAddress;
        if (this.getLocalIp().startsWith("unix:")) {
            if (!Epoll.isAvailable()) {
                DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                DedicatedServer.LOGGER.error("You are trying to use a Unix domain socket but you're not on a supported OS.");
                return false;
            }
            if (!GlobalConfiguration.get().proxies.velocity.enabled && !SpigotConfig.bungee) {
                DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                DedicatedServer.LOGGER.error("Unix domain sockets require IPs to be forwarded from a proxy.");
                return false;
            }
            bindAddress = new DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
        }
        else {
            InetAddress inetAddress = null;
            if (!this.getLocalIp().isEmpty()) {
                inetAddress = InetAddress.getByName(this.getLocalIp());
            }
            if (this.getPort() < 0) {
                this.setPort(properties.serverPort);
            }
            bindAddress = new InetSocketAddress(inetAddress, this.getPort());
        }
        this.initializeKeyPair();
        DedicatedServer.LOGGER.info("Starting Minecraft server on {}:{}", this.getLocalIp().isEmpty() ? "*" : this.getLocalIp(), this.getPort());
        try {
            this.getConnection().startTcpServerListener(bindAddress);
        }
        catch (final IOException var11) {
            DedicatedServer.LOGGER.warn("**** FAILED TO BIND TO PORT!");
            DedicatedServer.LOGGER.warn("The exception was: {}", var11.toString());
            DedicatedServer.LOGGER.warn("Perhaps a server is already running on that port?");
            throw new IllegalStateException("Failed to bind to port", var11);
        }
        super.server.loadPlugins();
        super.server.enablePlugins(PluginLoadOrder.STARTUP);
        final boolean usingProxy = SpigotConfig.bungee || GlobalConfiguration.get().proxies.velocity.enabled;
        final String proxyFlavor = GlobalConfiguration.get().proxies.velocity.enabled ? "Velocity" : "BungeeCord";
        final String proxyLink = GlobalConfiguration.get().proxies.velocity.enabled ? "https://docs.papermc.io/velocity/security" : "http://www.spigotmc.org/wiki/firewall-guide/";
        if (!this.usesAuthentication()) {
            DedicatedServer.LOGGER.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            DedicatedServer.LOGGER.warn("The server will make no attempt to authenticate usernames. Beware.");
            if (usingProxy) {
                DedicatedServer.LOGGER.warn("Whilst this makes it possible to use {}, unless access to your server is properly restricted, it also opens up the ability for hackers to connect with any username they choose.", proxyFlavor);
                DedicatedServer.LOGGER.warn("Please see {} for further information.", proxyLink);
            }
            else {
                DedicatedServer.LOGGER.warn("While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.");
            }
            DedicatedServer.LOGGER.warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
        }
        if (!OldUsersConverter.serverReadyAfterUserconversion(this)) {
            return false;
        }
        this.tickTimeLogger = new RemoteSampleLogger(TpsDebugDimensions.values().length, this.debugSubscribers(), RemoteDebugSampleType.TICK_TIME);
        final long nanos = Util.getNanos();
        super.services.nameToIdCache().resolveOfflineUsers(!this.usesAuthentication());
        DedicatedServer.LOGGER.info("Preparing level \"{}\"", this.getLevelIdName());
        this.loadLevel(super.storageSource.getLevelId());
        final long l = Util.getNanos() - nanos;
        final String string4 = String.format(Locale.ROOT, "%.3fs", l / 1.0E9);
        DedicatedServer.LOGGER.info("Done preparing level \"{}\" ({})", this.getLevelIdName(), string4);
        this.initPostWorld();
        if (properties.announcePlayerAchievements != null) {
            super.worldData.getGameRules().set(GameRules.SHOW_ADVANCEMENT_MESSAGES, properties.announcePlayerAchievements, this.overworld());
        }
        if (properties.enableQuery) {
            DedicatedServer.LOGGER.info("Starting GS4 status listener");
            this.queryThreadGs4 = QueryThreadGs4.create(this);
        }
        if (properties.enableRcon) {
            DedicatedServer.LOGGER.info("Starting remote control listener");
            this.rconThread = RconThread.create(this);
        }
        Threads.start();
        if (properties.enableJmxMonitoring) {
            MinecraftServerStatistics.registerJmxMonitoring(this);
            DedicatedServer.LOGGER.info("JMX monitoring enabled");
        }
        this.notificationManager().serverStarted();
        BossBarTask.startAll();
        return true;
    }
    
    public File getPluginsFolder() {
        return (File)super.options.valueOf("plugins");
    }
    
    @Override
    public boolean isEnforceWhitelist() {
        return this.settings.getProperties().enforceWhitelist.get();
    }
    
    @Override
    public void setEnforceWhitelist(final boolean enforceWhitelist) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.enforceWhitelist.update(this.registryAccess(), enforceWhitelist));
    }
    
    @Override
    public boolean isUsingWhitelist() {
        return this.settings.getProperties().whiteList.get();
    }
    
    @Override
    public void setUsingWhitelist(final boolean usingWhitelist) {
        new WhitelistToggleEvent(usingWhitelist).callEvent();
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.whiteList.update(this.registryAccess(), usingWhitelist));
    }
    
    @Override
    public void tickServer(final BooleanSupplier hasTimeLeft) {
        super.tickServer(hasTimeLeft);
        if (this.jsonRpcServer != null) {
            this.jsonRpcServer.tick();
        }
        final long millis = Util.getMillis();
        final int i = this.statusHeartbeatInterval();
        if (i > 0) {
            final long l = i * TimeUtil.MILLISECONDS_PER_SECOND;
            if (millis - this.lastHeartbeat >= l) {
                this.lastHeartbeat = millis;
                this.notificationManager().statusHeartbeat();
            }
        }
    }
    
    @Override
    public boolean saveAllChunks(final boolean suppressLogs, final boolean flush, final boolean force) {
        this.notificationManager().serverSaveStarted();
        final boolean flag = super.saveAllChunks(suppressLogs, flush, force);
        this.notificationManager().serverSaveCompleted();
        return flag;
    }
    
    @Override
    public boolean allowFlight() {
        return this.settings.getProperties().allowFlight.get();
    }
    
    public void setAllowFlight(final boolean allowFlight) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.allowFlight.update(this.registryAccess(), allowFlight));
    }
    
    @Override
    public DedicatedServerProperties getProperties() {
        return this.settings.getProperties();
    }
    
    public void setDifficulty(final Difficulty difficulty) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.difficulty.update(this.registryAccess(), difficulty));
        this.forceDifficulty();
    }
    
    public void forceDifficulty() {
    }
    
    public int viewDistance() {
        return this.settings.getProperties().viewDistance.get();
    }
    
    public void setViewDistance(final int viewDistance) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.viewDistance.update(this.registryAccess(), viewDistance));
        this.getPlayerList().setViewDistance(viewDistance);
    }
    
    public int simulationDistance() {
        return this.settings.getProperties().simulationDistance.get();
    }
    
    public void setSimulationDistance(final int simulationDistance) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.simulationDistance.update(this.registryAccess(), simulationDistance));
        this.getPlayerList().setSimulationDistance(simulationDistance);
    }
    
    @Override
    public SystemReport fillServerSystemReport(final SystemReport report) {
        report.setDetail("Is Modded", () -> this.getModdedStatus().fullDescription());
        report.setDetail("Type", () -> "Dedicated Server (map_server.txt)");
        return report;
    }
    
    @Override
    public void dumpServerProperties(final Path path) throws IOException {
        final DedicatedServerProperties properties = this.getProperties();
        try (final Writer bufferedWriter = Files.newBufferedWriter(path, new OpenOption[0])) {
            bufferedWriter.write(String.format(Locale.ROOT, "sync-chunk-writes=%s%n", properties.syncChunkWrites));
            bufferedWriter.write(String.format(Locale.ROOT, "gamemode=%s%n", properties.gameMode.get()));
            bufferedWriter.write(String.format(Locale.ROOT, "entity-broadcast-range-percentage=%d%n", properties.entityBroadcastRangePercentage.get()));
            bufferedWriter.write(String.format(Locale.ROOT, "max-world-size=%d%n", properties.maxWorldSize));
            bufferedWriter.write(String.format(Locale.ROOT, "view-distance=%d%n", properties.viewDistance.get()));
            bufferedWriter.write(String.format(Locale.ROOT, "simulation-distance=%d%n", properties.simulationDistance.get()));
            bufferedWriter.write(String.format(Locale.ROOT, "generate-structures=%s%n", properties.worldOptions.generateStructures()));
            bufferedWriter.write(String.format(Locale.ROOT, "use-native=%s%n", properties.useNativeTransport));
            bufferedWriter.write(String.format(Locale.ROOT, "rate-limit=%d%n", properties.rateLimitPacketsPerSecond));
        }
    }
    
    @Override
    public void onServerExit() {
        if (this.serverTextFilter != null) {
            this.serverTextFilter.close();
        }
        if (this.gui != null) {
            this.gui.close();
        }
        if (this.rconThread != null) {
            this.rconThread.stopNonBlocking();
        }
        if (this.queryThreadGs4 != null) {}
        if (this.jsonRpcServer != null) {
            try {
                this.jsonRpcServer.stop(true);
            }
            catch (final InterruptedException var2) {
                DedicatedServer.LOGGER.error("Interrupted while stopping the management server", var2);
            }
        }
        super.hasFullyShutdown = true;
        System.exit(super.abnormalExit ? 70 : 0);
    }
    
    @Override
    public void tickConnection() {
        super.tickConnection();
        this.handleConsoleInputs();
    }
    
    public void handleConsoleInput(final String msg, final CommandSourceStack source) {
        if (msg.equalsIgnoreCase("paper debug chunks --async")) {
            DedicatedServer.LOGGER.info("Scheduling async debug chunks");
            final Runnable run = () -> {
                DedicatedServer.LOGGER.info("Async debug chunks executing");
                ChunkTaskScheduler.dumpAllChunkLoadInfo(this, false);
                final CommandSender sender = MinecraftServer.getServer().console;
                final File file = ChunkTaskScheduler.getChunkDebugFile();
                sender.sendMessage(Component.text("Writing chunk information dump to " + String.valueOf(file), (TextColor)NamedTextColor.GREEN));
                try {
                    JsonUtil.writeJson(ChunkTaskScheduler.debugAllWorlds(this), file);
                    sender.sendMessage(Component.text("Successfully written chunk information!", NamedTextColor.GREEN));
                }
                catch (final Throwable thr) {
                    MinecraftServer.LOGGER.warn("Failed to dump chunk information to file " + file.toString(), thr);
                    sender.sendMessage(Component.text("Failed to dump chunk information, see console", NamedTextColor.RED));
                }
                return;
            };
            final Thread t = new Thread(run);
            t.setName("Async debug thread #" + DedicatedServer.ASYNC_DEBUG_CHUNKS_COUNT.getAndIncrement());
            t.setDaemon(true);
            t.start();
            return;
        }
        this.serverCommandQueue.add(new ConsoleInput(msg, source));
    }
    
    public void handleConsoleInputs() {
        ConsoleInput consoleInput;
        while ((consoleInput = this.serverCommandQueue.poll()) != null) {
            final ServerCommandEvent event = new ServerCommandEvent(super.console, consoleInput.msg);
            super.server.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                continue;
            }
            consoleInput = new ConsoleInput(event.getCommand(), consoleInput.source);
            this.getCommands().performPrefixedCommand(consoleInput.source, consoleInput.msg);
        }
    }
    
    @Override
    public boolean isDedicatedServer() {
        return true;
    }
    
    @Override
    public int getRateLimitPacketsPerSecond() {
        return this.getProperties().rateLimitPacketsPerSecond;
    }
    
    @Override
    public boolean useNativeTransport() {
        return UniverseConfig.nettyTransportType == NettyTransportType.EPOLL && this.getProperties().useNativeTransport;
    }
    
    @Override
    public boolean isIoUringEnabled() {
        return UniverseConfig.nettyTransportType == NettyTransportType.IO_URING && this.getProperties().useNativeTransport && this.getProperties().networkCompressionThreshold <= 0;
    }
    
    @Override
    public DedicatedPlayerList getPlayerList() {
        return (DedicatedPlayerList)super.getPlayerList();
    }
    
    @Override
    public int getMaxPlayers() {
        return this.settings.getProperties().maxPlayers.get();
    }
    
    public void setMaxPlayers(final int maxPlayers) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.maxPlayers.update(this.registryAccess(), maxPlayers));
    }
    
    @Override
    public boolean isPublished() {
        return true;
    }
    
    @Override
    public String getServerIp() {
        return this.getLocalIp();
    }
    
    @Override
    public int getServerPort() {
        return this.getPort();
    }
    
    @Override
    public String getServerName() {
        return this.getMotd();
    }
    
    public void showGui() {
        if (this.gui == null) {
            this.gui = MinecraftServerGui.showFrameFor(this);
        }
    }
    
    public int spawnProtectionRadius() {
        return this.getProperties().spawnProtection.get();
    }
    
    public void setSpawnProtectionRadius(final int radius) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.spawnProtection.update(this.registryAccess(), radius));
    }
    
    @Override
    public boolean isUnderSpawnProtection(final ServerLevel level, final BlockPos pos, final Player player) {
        final LevelData.RespawnData respawnData = level.getRespawnData();
        if (level.dimension() != respawnData.dimension()) {
            return false;
        }
        if (this.getPlayerList().getOps().isEmpty()) {
            return false;
        }
        if (this.getPlayerList().isOp(player.nameAndId())) {
            return false;
        }
        if (this.spawnProtectionRadius() <= 0) {
            return false;
        }
        final BlockPos blockPos = respawnData.pos();
        final int abs = Mth.abs(pos.getX() - blockPos.getX());
        final int abs2 = Mth.abs(pos.getZ() - blockPos.getZ());
        final int max = Math.max(abs, abs2);
        return max <= this.spawnProtectionRadius();
    }
    
    @Override
    public boolean repliesToStatus() {
        return this.getProperties().enableStatus.get();
    }
    
    public void setRepliesToStatus(final boolean repliesToStatus) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.enableStatus.update(this.registryAccess(), repliesToStatus));
    }
    
    @Override
    public boolean hidesOnlinePlayers() {
        return this.getProperties().hideOnlinePlayers.get();
    }
    
    public void setHidesOnlinePlayers(final boolean hidesOnlinePlayers) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.hideOnlinePlayers.update(this.registryAccess(), hidesOnlinePlayers));
    }
    
    @Override
    public LevelBasedPermissionSet operatorUserPermissions() {
        return this.getProperties().opPermissions.get();
    }
    
    public void setOperatorUserPermissions(final LevelBasedPermissionSet permissions) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.opPermissions.update(this.registryAccess(), permissions));
    }
    
    @Override
    public PermissionSet getFunctionCompilationPermissions() {
        return this.getProperties().functionPermissions;
    }
    
    @Override
    public int playerIdleTimeout() {
        return this.settings.getProperties().playerIdleTimeout.get();
    }
    
    @Override
    public void setPlayerIdleTimeout(final int idleTimeout) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.playerIdleTimeout.update(this.registryAccess(), idleTimeout));
    }
    
    public int statusHeartbeatInterval() {
        return this.settings.getProperties().statusHeartbeatInterval.get();
    }
    
    public void setStatusHeartbeatInterval(final int heartbeatInterval) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.statusHeartbeatInterval.update(this.registryAccess(), heartbeatInterval));
    }
    
    @Override
    public String getMotd() {
        return super.getMotd();
    }
    
    @Override
    public void setMotd(final String motd) {
        super.setMotd(motd);
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.motd.update(this.registryAccess(), this.getMotd()));
    }
    
    @Override
    public boolean shouldRconBroadcast() {
        return this.getProperties().broadcastRconToOps;
    }
    
    @Override
    public boolean shouldInformAdmins() {
        return this.getProperties().broadcastConsoleToOps;
    }
    
    @Override
    public int getAbsoluteMaxWorldSize() {
        return this.getProperties().maxWorldSize;
    }
    
    @Override
    public int getCompressionThreshold() {
        return this.getProperties().networkCompressionThreshold;
    }
    
    @Override
    public boolean enforceSecureProfile() {
        if (UniverseConfig.disableChatReporting) {
            return false;
        }
        final DedicatedServerProperties properties = this.getProperties();
        return properties.enforceSecureProfile && GlobalConfiguration.get().proxies.isProxyOnlineMode() && super.services.canValidateProfileKeys();
    }
    
    @Override
    public boolean logIPs() {
        return this.getProperties().logIPs;
    }
    
    protected boolean convertOldUsers() {
        boolean flag = false;
        for (int i = 0; !flag && i <= 2; flag = OldUsersConverter.convertUserBanlist(this), ++i) {
            if (i > 0) {
                DedicatedServer.LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                this.waitForRetry();
            }
        }
        boolean flag2 = false;
        for (int var7 = 0; !flag2 && var7 <= 2; flag2 = OldUsersConverter.convertIpBanlist(this), ++var7) {
            if (var7 > 0) {
                DedicatedServer.LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                this.waitForRetry();
            }
        }
        boolean flag3 = false;
        for (int var8 = 0; !flag3 && var8 <= 2; flag3 = OldUsersConverter.convertOpsList(this), ++var8) {
            if (var8 > 0) {
                DedicatedServer.LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                this.waitForRetry();
            }
        }
        boolean flag4 = false;
        for (int var9 = 0; !flag4 && var9 <= 2; flag4 = OldUsersConverter.convertWhiteList(this), ++var9) {
            if (var9 > 0) {
                DedicatedServer.LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                this.waitForRetry();
            }
        }
        boolean flag5 = false;
        for (int var10 = 0; !flag5 && var10 <= 2; flag5 = OldUsersConverter.convertPlayers(this), ++var10) {
            if (var10 > 0) {
                DedicatedServer.LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                this.waitForRetry();
            }
        }
        return flag || flag2 || flag3 || flag4 || flag5;
    }
    
    private void waitForRetry() {
        try {
            Thread.sleep(5000L);
        }
        catch (final InterruptedException ex) {}
    }
    
    public long getMaxTickLength() {
        return this.getProperties().maxTickTime;
    }
    
    @Override
    public int getMaxChainedNeighborUpdates() {
        return this.getProperties().maxChainedNeighborUpdates;
    }
    
    @Override
    public String getPluginNames() {
        final StringBuilder result = new StringBuilder();
        final Plugin[] plugins = super.server.getPluginManager().getPlugins();
        result.append(super.server.getName());
        result.append(" on Bukkit ");
        result.append(super.server.getBukkitVersion());
        if (plugins.length > 0 && super.server.getQueryPlugins()) {
            result.append(": ");
            for (int i = 0; i < plugins.length; ++i) {
                if (i > 0) {
                    result.append("; ");
                }
                result.append(plugins[i].getDescription().getName());
                result.append(" ");
                result.append(plugins[i].getDescription().getVersion().replaceAll(";", ","));
            }
        }
        return result.toString();
    }
    
    @Override
    public String runCommand(final String command) {
        throw new UnsupportedOperationException("Not supported - remote source required.");
    }
    
    public String runCommand(final RconConsoleSource rconConsoleSource, final String s) {
        if (s.isBlank()) {
            return "";
        }
        rconConsoleSource.prepareForCommand();
        this.executeBlocking(() -> {
            final CommandSourceStack wrapper = rconConsoleSource.createCommandSourceStack();
            final RemoteServerCommandEvent event = new RemoteServerCommandEvent(rconConsoleSource.getBukkitSender(wrapper), s);
            super.server.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            else {
                this.getCommands().performPrefixedCommand(wrapper, event.getCommand());
                return;
            }
        });
        return rconConsoleSource.getCommandResponse();
    }
    
    @Override
    public void stopServer() {
        this.notificationManager().serverShuttingDown();
        super.stopServer();
    }
    
    @Override
    public boolean isSingleplayerOwner(final NameAndId nameAndId) {
        return false;
    }
    
    @Override
    public int getScaledTrackingDistance(final int trackingDistance) {
        return this.entityBroadcastRangePercentage() * trackingDistance / 100;
    }
    
    public int entityBroadcastRangePercentage() {
        return this.getProperties().entityBroadcastRangePercentage.get();
    }
    
    public void setEntityBroadcastRangePercentage(final int entityBroadcastRangePercentage) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.entityBroadcastRangePercentage.update(this.registryAccess(), entityBroadcastRangePercentage));
    }
    
    @Override
    public String getLevelIdName() {
        return super.storageSource.getLevelId();
    }
    
    @Override
    public boolean forceSynchronousWrites() {
        return this.settings.getProperties().syncChunkWrites;
    }
    
    @Override
    public TextFilter createTextFilterForPlayer(final ServerPlayer player) {
        return (this.serverTextFilter != null) ? this.serverTextFilter.createContext(player.getGameProfile()) : TextFilter.DUMMY;
    }
    
    @Override
    public GameType getForcedGameType() {
        return this.forceGameMode() ? super.worldData.getGameType() : null;
    }
    
    public boolean forceGameMode() {
        return this.settings.getProperties().forceGameMode.get();
    }
    
    public void setForceGameMode(final boolean forceGameMode) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.forceGameMode.update(this.registryAccess(), forceGameMode));
        this.enforceGameTypeForPlayers(this.getForcedGameType());
    }
    
    public GameType gameMode() {
        return this.getProperties().gameMode.get();
    }
    
    public void setGameMode(final GameType gameMode) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.gameMode.update(this.registryAccess(), gameMode));
        super.worldData.setGameType(this.gameMode());
        this.enforceGameTypeForPlayers(this.getForcedGameType());
    }
    
    @Override
    public Optional<ServerResourcePackInfo> getServerResourcePack() {
        return this.settings.getProperties().serverResourcePackInfo;
    }
    
    @Override
    public void endMetricsRecordingTick() {
        super.endMetricsRecordingTick();
        this.isTickTimeLoggingEnabled = this.debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.DEDICATED_SERVER_TICK_TIME);
    }
    
    public SampleLogger getTickTimeLogger() {
        return this.tickTimeLogger;
    }
    
    @Override
    public boolean isTickTimeLoggingEnabled() {
        return this.isTickTimeLoggingEnabled;
    }
    
    @Override
    public boolean acceptsTransfers() {
        return this.settings.getProperties().acceptsTransfers.get();
    }
    
    public void setAcceptsTransfers(final boolean acceptsTransfers) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.acceptsTransfers.update(this.registryAccess(), acceptsTransfers));
    }
    
    @Override
    public ServerLinks serverLinks() {
        return this.serverLinks;
    }
    
    public int pauseWhenEmptySeconds() {
        return this.settings.getProperties().pauseWhenEmptySeconds.get();
    }
    
    public void setPauseWhenEmptySeconds(final int pauseWhenEmptySeconds) {
        this.settings.update(dedicatedServerProperties -> dedicatedServerProperties.pauseWhenEmptySeconds.update(this.registryAccess(), pauseWhenEmptySeconds));
    }
    
    private static ServerLinks createServerLinks(final DedicatedServerSettings settings) {
        final Optional<URI> optional = parseBugReportLink(settings.getProperties());
        return optional.map(uri -> new ServerLinks(List.of(ServerLinks.KnownLinkType.BUG_REPORT.create(uri)))).orElse(ServerLinks.EMPTY);
    }
    
    private static Optional<URI> parseBugReportLink(final DedicatedServerProperties properties) {
        final String string = properties.bugReportLink;
        if (string.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Util.parseAndValidateUntrustedUri(string));
        }
        catch (final Exception var3) {
            DedicatedServer.LOGGER.warn("Failed to parse bug link {}", string, var3);
            return Optional.empty();
        }
    }
    
    @Override
    public Map<String, String> getCodeOfConducts() {
        return this.codeOfConductTexts;
    }
    
    @Override
    public boolean isDebugging() {
        return this.getProperties().debug;
    }
    
    @Override
    public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
        return super.console;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ASYNC_DEBUG_CHUNKS_COUNT = new AtomicInteger();
    }
}
