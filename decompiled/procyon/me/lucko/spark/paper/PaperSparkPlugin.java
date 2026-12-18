// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import me.lucko.spark.api.Spark;
import me.lucko.spark.paper.common.platform.PlatformInfo;
import me.lucko.spark.paper.common.platform.world.WorldInfoProvider;
import me.lucko.spark.paper.common.platform.serverconfig.ServerConfigProvider;
import me.lucko.spark.paper.common.monitor.ping.PlayerPingProvider;
import java.util.function.Function;
import org.bukkit.plugin.Plugin;
import java.util.Arrays;
import me.lucko.spark.paper.common.sampler.source.SourceMetadata;
import me.lucko.spark.paper.common.util.classfinder.ClassFinder;
import me.lucko.spark.paper.common.sampler.source.ClassSourceLookup;
import me.lucko.spark.paper.common.tick.TickReporter;
import me.lucko.spark.paper.common.tick.TickHook;
import java.util.logging.Level;
import java.util.stream.Stream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import org.bukkit.command.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.sampler.ThreadDumper;
import me.lucko.spark.paper.api.PaperClassLookup;
import me.lucko.spark.paper.api.PaperScheduler;
import java.util.logging.Logger;
import org.bukkit.Server;
import me.lucko.spark.paper.common.SparkPlugin;
import me.lucko.spark.paper.api.PaperSparkModule;

public class PaperSparkPlugin implements PaperSparkModule, SparkPlugin
{
    private final Server server;
    private final java.util.logging.Logger logger;
    private final PaperScheduler scheduler;
    private final PaperClassLookup classLookup;
    private final PaperTickHook tickHook;
    private final PaperTickReporter tickReporter;
    private final ThreadDumper gameThreadDumper;
    private final SparkPlatform platform;
    
    public PaperSparkPlugin(final Server server, final java.util.logging.Logger logger, final PaperScheduler scheduler, final PaperClassLookup classLookup) {
        this.server = server;
        this.logger = logger;
        this.scheduler = scheduler;
        this.classLookup = classLookup;
        this.tickHook = new PaperTickHook();
        this.tickReporter = new PaperTickReporter();
        this.gameThreadDumper = new ThreadDumper.Specific(Thread.currentThread());
        this.platform = new SparkPlatform(this);
    }
    
    @Override
    public void enable() {
        this.platform.enable();
    }
    
    @Override
    public void disable() {
        this.platform.disable();
    }
    
    @Override
    public void executeCommand(final CommandSender sender, final String[] args) {
        this.platform.executeCommand((me.lucko.spark.paper.common.command.sender.CommandSender)new PaperCommandSender(sender), args);
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String[] args) {
        return this.platform.tabCompleteCommand((me.lucko.spark.paper.common.command.sender.CommandSender)new PaperCommandSender(sender), args);
    }
    
    @Override
    public boolean hasPermission(final CommandSender sender) {
        return this.platform.hasPermissionForAnyCommand((me.lucko.spark.paper.common.command.sender.CommandSender)new PaperCommandSender(sender));
    }
    
    @Override
    public Collection<String> getPermissions() {
        return this.platform.getAllSparkPermissions();
    }
    
    @Override
    public void onServerTickStart() {
        this.tickHook.onTick();
    }
    
    @Override
    public void onServerTickEnd(final double duration) {
        this.tickReporter.onTick(duration);
    }
    
    @Override
    public String getVersion() {
        return "1.10.152";
    }
    
    @Override
    public Path getPluginDirectory() {
        return this.server.getPluginsFolder().toPath().resolve("spark");
    }
    
    @Override
    public String getCommandName() {
        return "spark";
    }
    
    @Override
    public Stream<PaperCommandSender> getCommandSenders() {
        return Stream.concat((Stream<?>)this.server.getOnlinePlayers().stream(), (Stream<?>)Stream.of(this.server.getConsoleSender())).map(x$0 -> new PaperCommandSender((CommandSender)x$0));
    }
    
    @Override
    public void executeAsync(final Runnable task) {
        this.scheduler.executeAsync(task);
    }
    
    @Override
    public void executeSync(final Runnable task) {
        this.scheduler.executeSync(task);
    }
    
    @Override
    public void log(final Level level, final String msg) {
        this.logger.log(level, msg);
    }
    
    @Override
    public void log(final Level level, final String msg, final Throwable throwable) {
        this.logger.log(level, msg, throwable);
    }
    
    @Override
    public ThreadDumper getDefaultThreadDumper() {
        return this.gameThreadDumper;
    }
    
    @Override
    public TickHook createTickHook() {
        return this.tickHook;
    }
    
    @Override
    public TickReporter createTickReporter() {
        return this.tickReporter;
    }
    
    @Override
    public ClassSourceLookup createClassSourceLookup() {
        return (ClassSourceLookup)new PaperClassSourceLookup();
    }
    
    @Override
    public ClassFinder createClassFinder() {
        return className -> {
            try {
                return this.classLookup.lookup(className);
            }
            catch (final Exception e) {
                return null;
            }
        };
    }
    
    @Override
    public Collection<SourceMetadata> getKnownSources() {
        return SourceMetadata.gather((Collection)Arrays.asList(this.server.getPluginManager().getPlugins()), (Function)Plugin::getName, plugin -> plugin.getPluginMeta().getVersion(), plugin -> String.join(", ", plugin.getPluginMeta().getAuthors()), plugin -> plugin.getPluginMeta().getDescription());
    }
    
    @Override
    public PlayerPingProvider createPlayerPingProvider() {
        return new PaperPlayerPingProvider(this.server);
    }
    
    @Override
    public ServerConfigProvider createServerConfigProvider() {
        return new PaperServerConfigProvider();
    }
    
    @Override
    public WorldInfoProvider createWorldInfoProvider() {
        return new PaperWorldInfoProvider(this.server);
    }
    
    @Override
    public PlatformInfo getPlatformInfo() {
        return PaperPlatformInfo.INSTANCE;
    }
    
    @Override
    public void registerApi(final Spark api) {
    }
}
