// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.format.TextDecoration;
import java.util.function.Supplier;
import java.util.LinkedHashMap;
import me.lucko.spark.paper.common.command.tabcomplete.CompletionSupplier;
import me.lucko.spark.paper.common.command.tabcomplete.TabCompleter;
import java.util.Collections;
import me.lucko.spark.paper.common.command.Arguments;
import java.util.Collection;
import java.util.ArrayList;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDateTime;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Path;
import me.lucko.spark.paper.common.util.classfinder.ClassFinder;
import me.lucko.spark.paper.common.sampler.source.ClassSourceLookup;
import me.lucko.spark.api.Spark;
import me.lucko.spark.paper.common.api.SparkApi;
import me.lucko.spark.paper.common.monitor.net.NetworkMonitor;
import me.lucko.spark.paper.common.monitor.cpu.CpuMonitor;
import me.lucko.spark.paper.common.monitor.ping.PlayerPingProvider;
import java.util.Iterator;
import me.lucko.spark.paper.common.monitor.tick.SparkTickStatistics;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import me.lucko.spark.paper.common.command.modules.ActivityLogModule;
import me.lucko.spark.paper.common.command.modules.HeapAnalysisModule;
import me.lucko.spark.paper.common.command.modules.GcMonitoringModule;
import me.lucko.spark.paper.common.command.modules.TickMonitoringModule;
import me.lucko.spark.paper.common.command.modules.HealthModule;
import me.lucko.spark.paper.common.command.modules.SamplerModule;
import me.lucko.spark.paper.common.util.config.FileConfiguration;
import me.lucko.spark.paper.common.util.config.RuntimeConfiguration;
import me.lucko.spark.paper.common.platform.PlatformInfo;
import me.lucko.spark.paper.common.util.log.Logger;
import me.lucko.spark.paper.common.util.log.SparkStaticLogger;
import com.google.common.collect.ImmutableMap;
import java.util.concurrent.atomic.AtomicBoolean;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectorStatistics;
import java.util.Map;
import me.lucko.spark.paper.common.platform.PlatformStatisticsProvider;
import me.lucko.spark.paper.common.monitor.ping.PingStatistics;
import me.lucko.spark.paper.common.monitor.tick.TickStatistics;
import me.lucko.spark.paper.common.tick.TickReporter;
import me.lucko.spark.paper.common.tick.TickHook;
import me.lucko.spark.paper.common.sampler.BackgroundSamplerManager;
import me.lucko.spark.paper.common.sampler.SamplerContainer;
import me.lucko.spark.paper.common.activitylog.ActivityLog;
import java.util.concurrent.locks.ReentrantLock;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.CommandModule;
import java.util.List;
import me.lucko.spark.paper.common.ws.TrustedKeyStore;
import me.lucko.spark.paper.lib.bytesocks.BytesocksClient;
import me.lucko.spark.paper.common.util.BytebinClient;
import me.lucko.spark.paper.common.util.config.Configuration;
import me.lucko.spark.paper.common.util.TemporaryFiles;
import java.time.format.DateTimeFormatter;

public class SparkPlatform
{
    private static final DateTimeFormatter DATE_TIME_FORMATTER;
    private final SparkPlugin plugin;
    private final TemporaryFiles temporaryFiles;
    private final Configuration configuration;
    private final String viewerUrl;
    private final BytebinClient bytebinClient;
    private final BytesocksClient bytesocksClient;
    private final TrustedKeyStore trustedKeyStore;
    private final boolean disableResponseBroadcast;
    private final List<CommandModule> commandModules;
    private final List<Command> commands;
    private final ReentrantLock commandExecuteLock;
    private final ActivityLog activityLog;
    private final SamplerContainer samplerContainer;
    private final BackgroundSamplerManager backgroundSamplerManager;
    private final TickHook tickHook;
    private final TickReporter tickReporter;
    private final TickStatistics tickStatistics;
    private final PingStatistics pingStatistics;
    private final PlatformStatisticsProvider statisticsProvider;
    private Map<String, GarbageCollectorStatistics> startupGcStatistics;
    private long serverNormalOperationStartTime;
    private final AtomicBoolean enabled;
    
    public SparkPlatform(final SparkPlugin plugin) {
        this.commandExecuteLock = new ReentrantLock(true);
        this.startupGcStatistics = (Map<String, GarbageCollectorStatistics>)ImmutableMap.of();
        this.enabled = new AtomicBoolean(false);
        SparkStaticLogger.setLogger(this.plugin = plugin);
        this.temporaryFiles = new TemporaryFiles((this.plugin.getPlatformInfo().getType() == PlatformInfo.Type.CLIENT) ? this.plugin.getPluginDirectory().resolve("tmp-client") : this.plugin.getPluginDirectory().resolve("tmp"));
        this.configuration = Configuration.combining(RuntimeConfiguration.SYSTEM_PROPERTIES, RuntimeConfiguration.ENVIRONMENT_VARIABLES, new FileConfiguration(this.plugin.getPluginDirectory().resolve("config.json")));
        this.viewerUrl = this.configuration.getString("viewerUrl", "https://spark.lucko.me/");
        final String bytebinUrl = this.configuration.getString("bytebinUrl", "https://spark-usercontent.lucko.me/");
        final String bytesocksHost = this.configuration.getString("bytesocksHost", "spark-usersockets.lucko.me");
        this.bytebinClient = new BytebinClient(bytebinUrl, "spark-plugin");
        this.bytesocksClient = BytesocksClient.create(bytesocksHost, "spark-plugin");
        this.trustedKeyStore = new TrustedKeyStore(this.configuration);
        this.disableResponseBroadcast = this.configuration.getBoolean("disableResponseBroadcast", false);
        this.commandModules = ImmutableList.of(new SamplerModule(), new HealthModule(), new TickMonitoringModule(), new GcMonitoringModule(), new HeapAnalysisModule(), new ActivityLogModule());
        final ImmutableList.Builder<Command> commandsBuilder = ImmutableList.builder();
        for (final CommandModule commandModule : this.commandModules) {
            final CommandModule module = commandModule;
            final ImmutableList.Builder<Command> obj = commandsBuilder;
            Objects.requireNonNull(obj);
            commandModule.registerCommands((Consumer<Command>)obj::add);
        }
        this.commands = commandsBuilder.build();
        (this.activityLog = new ActivityLog(plugin.getPluginDirectory().resolve("activity.json"))).load();
        this.samplerContainer = new SamplerContainer();
        this.backgroundSamplerManager = new BackgroundSamplerManager(this, this.configuration);
        TickStatistics tickStatistics = plugin.createTickStatistics();
        this.tickHook = plugin.createTickHook();
        this.tickReporter = plugin.createTickReporter();
        if (tickStatistics == null && (this.tickHook != null || this.tickReporter != null)) {
            tickStatistics = new SparkTickStatistics();
        }
        this.tickStatistics = tickStatistics;
        final PlayerPingProvider pingProvider = plugin.createPlayerPingProvider();
        this.pingStatistics = ((pingProvider != null) ? new PingStatistics(pingProvider) : null);
        this.statisticsProvider = new PlatformStatisticsProvider(this);
    }
    
    public void enable() {
        if (!this.enabled.compareAndSet(false, true)) {
            throw new RuntimeException("Platform has already been enabled!");
        }
        if (this.tickHook != null && this.tickStatistics instanceof SparkTickStatistics) {
            this.tickHook.addCallback((TickHook.Callback)this.tickStatistics);
            this.tickHook.start();
        }
        if (this.tickReporter != null && this.tickStatistics instanceof SparkTickStatistics) {
            this.tickReporter.addCallback((TickReporter.Callback)this.tickStatistics);
            this.tickReporter.start();
        }
        if (this.pingStatistics != null) {
            this.pingStatistics.start();
        }
        CpuMonitor.ensureMonitoring();
        NetworkMonitor.ensureMonitoring();
        this.plugin.executeAsync(() -> {
            this.startupGcStatistics = GarbageCollectorStatistics.pollStats();
            this.serverNormalOperationStartTime = System.currentTimeMillis();
            return;
        });
        final SparkApi api = new SparkApi(this);
        this.plugin.registerApi(api);
        SparkApi.register(api);
        this.backgroundSamplerManager.initialise();
    }
    
    public void disable() {
        if (this.tickHook != null) {
            this.tickHook.close();
        }
        if (this.tickReporter != null) {
            this.tickReporter.close();
        }
        if (this.pingStatistics != null) {
            this.pingStatistics.close();
        }
        for (final CommandModule module : this.commandModules) {
            module.close();
        }
        this.samplerContainer.close();
        SparkApi.unregister();
        this.temporaryFiles.deleteTemporaryFiles();
    }
    
    public SparkPlugin getPlugin() {
        return this.plugin;
    }
    
    public TemporaryFiles getTemporaryFiles() {
        return this.temporaryFiles;
    }
    
    public Configuration getConfiguration() {
        return this.configuration;
    }
    
    public String getViewerUrl() {
        return this.viewerUrl;
    }
    
    public BytebinClient getBytebinClient() {
        return this.bytebinClient;
    }
    
    public BytesocksClient getBytesocksClient() {
        return this.bytesocksClient;
    }
    
    public TrustedKeyStore getTrustedKeyStore() {
        return this.trustedKeyStore;
    }
    
    public boolean shouldBroadcastResponse() {
        return !this.disableResponseBroadcast;
    }
    
    public List<Command> getCommands() {
        return this.commands;
    }
    
    public ActivityLog getActivityLog() {
        return this.activityLog;
    }
    
    public SamplerContainer getSamplerContainer() {
        return this.samplerContainer;
    }
    
    public BackgroundSamplerManager getBackgroundSamplerManager() {
        return this.backgroundSamplerManager;
    }
    
    public TickHook getTickHook() {
        return this.tickHook;
    }
    
    public TickReporter getTickReporter() {
        return this.tickReporter;
    }
    
    public PlatformStatisticsProvider getStatisticsProvider() {
        return this.statisticsProvider;
    }
    
    public ClassSourceLookup createClassSourceLookup() {
        return this.plugin.createClassSourceLookup();
    }
    
    public ClassFinder createClassFinder() {
        return this.plugin.createClassFinder();
    }
    
    public TickStatistics getTickStatistics() {
        return this.tickStatistics;
    }
    
    public PingStatistics getPingStatistics() {
        return this.pingStatistics;
    }
    
    public Map<String, GarbageCollectorStatistics> getStartupGcStatistics() {
        return this.startupGcStatistics;
    }
    
    public long getServerNormalOperationStartTime() {
        return this.serverNormalOperationStartTime;
    }
    
    public boolean hasEnabled() {
        return this.enabled.get();
    }
    
    public Path resolveSaveFile(final String prefix, final String extension) {
        final Path pluginFolder = this.plugin.getPluginDirectory();
        try {
            Files.createDirectories(pluginFolder, (FileAttribute<?>[])new FileAttribute[0]);
        }
        catch (final IOException ex) {}
        return pluginFolder.resolve(prefix + "-" + SparkPlatform.DATE_TIME_FORMATTER.format(LocalDateTime.now()) + "." + extension);
    }
    
    private List<Command> getAvailableCommands(final CommandSender sender) {
        if (sender.hasPermission("spark")) {
            return this.commands;
        }
        return this.commands.stream().filter(c -> sender.hasPermission("spark." + c.primaryAlias())).collect((Collector<? super Object, ?, List<Command>>)Collectors.toList());
    }
    
    public Set<String> getAllSparkPermissions() {
        return Stream.concat((Stream<?>)Stream.of("spark"), this.commands.stream().map((Function<? super Object, ?>)Command::primaryAlias).map(alias -> "spark." + alias)).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
    }
    
    public boolean hasPermissionForAnyCommand(final CommandSender sender) {
        return !this.getAvailableCommands(sender).isEmpty();
    }
    
    public CompletableFuture<Void> executeCommand(final CommandSender sender, final String[] args) {
        final CompletableFuture<Void> future = new CompletableFuture<Void>();
        final AtomicReference<Thread> executorThread = new AtomicReference<Thread>();
        final AtomicReference<Thread> timeoutThread = new AtomicReference<Thread>();
        final AtomicBoolean completed = new AtomicBoolean(false);
        this.plugin.executeAsync(() -> {
            executorThread.set(Thread.currentThread());
            this.commandExecuteLock.lock();
            try {
                this.executeCommand0(sender, args);
                future.complete(null);
            }
            catch (final Throwable e) {
                this.plugin.log(Level.SEVERE, "Exception occurred whilst executing a spark command", e);
                future.completeExceptionally(e);
            }
            finally {
                this.commandExecuteLock.unlock();
                executorThread.set(null);
                completed.set(true);
                final Thread timeout = timeoutThread.get();
                if (timeout != null) {
                    timeout.interrupt();
                }
            }
            return;
        });
        this.plugin.executeAsync(() -> {
            timeoutThread.set(Thread.currentThread());
            final int warningIntervalSeconds = 5;
            try {
                if (!completed.get()) {
                    for (int i = 1; i <= 3; ++i) {
                        try {
                            Thread.sleep(warningIntervalSeconds * 1000);
                        }
                        catch (final InterruptedException ex) {}
                        if (!completed.get()) {
                            final Thread executor = executorThread.get();
                            if (executor == null) {
                                this.getPlugin().log(Level.WARNING, "A command execution has not completed after " + i * warningIntervalSeconds + " seconds but there is no executor present. Perhaps the executor shutdown?");
                                this.getPlugin().log(Level.WARNING, "If the command subsequently completes without any errors, this warning should be ignored. :)");
                            }
                            else {
                                final String stackTrace = Arrays.stream(executor.getStackTrace()).map(el -> "  " + el.toString()).collect((Collector<? super Object, ?, String>)Collectors.joining("\n"));
                                this.getPlugin().log(Level.WARNING, "A command execution has not completed after " + i * warningIntervalSeconds + " seconds, it *might* be stuck. Trace: \n" + stackTrace);
                                this.getPlugin().log(Level.WARNING, "If the command subsequently completes without any errors, this warning should be ignored. :)");
                            }
                        }
                    }
                }
            }
            finally {
                timeoutThread.set(null);
            }
            return;
        });
        return future;
    }
    
    private void executeCommand0(final CommandSender sender, final String[] args) {
        final CommandResponseHandler resp = new CommandResponseHandler(this, sender);
        final List<Command> commands = this.getAvailableCommands(sender);
        if (commands.isEmpty()) {
            resp.replyPrefixed(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return;
        }
        if (args.length == 0) {
            resp.replyPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("spark", NamedTextColor.WHITE))).append(Component.space())).append(Component.text("v" + this.getPlugin().getVersion(), NamedTextColor.GRAY))).build());
            final String helpCmd = "/" + this.getPlugin().getCommandName() + " help";
            resp.replyPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(Component.text("Run "))).append(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(helpCmd)).color((TextColor)NamedTextColor.WHITE)).clickEvent(ClickEvent.runCommand(helpCmd))).build())).append(Component.text(" to view usage information."))).build());
            return;
        }
        final ArrayList<String> rawArgs = new ArrayList<String>(Arrays.asList(args));
        final String alias = rawArgs.remove(0).toLowerCase();
        for (final Command command : commands) {
            if (command.aliases().contains(alias)) {
                resp.setCommandPrimaryAlias(command.primaryAlias());
                try {
                    command.executor().execute(this, sender, resp, new Arguments(rawArgs, command.allowSubCommand()));
                }
                catch (final Arguments.ParseException e) {
                    resp.replyPrefixed(Component.text(e.getMessage(), NamedTextColor.RED));
                }
                return;
            }
        }
        this.sendUsage(commands, resp);
    }
    
    public List<String> tabCompleteCommand(final CommandSender sender, final String[] args) {
        final List<Command> commands = this.getAvailableCommands(sender);
        if (commands.isEmpty()) {
            return Collections.emptyList();
        }
        final List<String> arguments = new ArrayList<String>(Arrays.asList(args));
        if (args.length <= 1) {
            final List<String> mainCommands = commands.stream().map((Function<? super Object, ?>)Command::primaryAlias).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
            return TabCompleter.create().at(0, CompletionSupplier.startsWith((Collection)mainCommands)).complete((List)arguments);
        }
        final String alias = arguments.remove(0);
        for (final Command command : commands) {
            if (command.aliases().contains(alias)) {
                return command.tabCompleter().completions(this, sender, arguments);
            }
        }
        return Collections.emptyList();
    }
    
    private void sendUsage(final List<Command> commands, final CommandResponseHandler sender) {
        sender.replyPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("spark", NamedTextColor.WHITE))).append(Component.space())).append(Component.text("v" + this.getPlugin().getVersion(), NamedTextColor.GRAY))).build());
        for (final Command command : commands) {
            final String usage = "/" + this.getPlugin().getCommandName() + " " + command.primaryAlias();
            if (command.allowSubCommand()) {
                final Map<String, List<Command.ArgumentInfo>> argumentsBySubCommand = command.arguments().stream().collect((Collector<? super Object, ?, Map<String, List<Command.ArgumentInfo>>>)Collectors.groupingBy((Function<? super Object, ?>)Command.ArgumentInfo::subCommandName, (Supplier<R>)LinkedHashMap::new, (Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
                argumentsBySubCommand.forEach((subCommand, arguments) -> {
                    final String subCommandUsage = usage + " " + subCommand;
                    sender.reply(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(">", NamedTextColor.GOLD, TextDecoration.BOLD))).append(Component.space())).append(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(subCommandUsage)).color((TextColor)NamedTextColor.GRAY)).clickEvent(ClickEvent.suggestCommand(subCommandUsage))).build())).build());
                    arguments.iterator();
                    final Iterator iterator3;
                    while (iterator3.hasNext()) {
                        final Command.ArgumentInfo arg2 = iterator3.next();
                        if (arg2.argumentName().isEmpty()) {
                            continue;
                        }
                        else {
                            sender.reply(arg2.toComponent("      "));
                        }
                    }
                    return;
                });
            }
            else {
                sender.reply(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(">", NamedTextColor.GOLD, TextDecoration.BOLD))).append(Component.space())).append(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(usage)).color((TextColor)NamedTextColor.GRAY)).clickEvent(ClickEvent.suggestCommand(usage))).build())).build());
                for (final Command.ArgumentInfo arg : command.arguments()) {
                    sender.reply(arg.toComponent("    "));
                }
            }
        }
        sender.reply(Component.empty());
        sender.replyPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("For full usage information, please go to: "))).append(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("https://spark.lucko.me/docs/Command-Usage")).color((TextColor)NamedTextColor.WHITE)).clickEvent(ClickEvent.openUrl("https://spark.lucko.me/docs/Command-Usage"))).build())).build());
    }
    
    static {
        DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
    }
}
