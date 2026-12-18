// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.craftbukkit.CraftServer;
import java.util.Collection;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;
import io.papermc.paper.configuration.GlobalConfiguration;
import com.universeprojects.spark.UniverseSparkPlugin;
import java.util.Iterator;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import io.papermc.paper.plugin.entrypoint.classloader.group.PaperPluginClassLoaderStorage;
import net.minecraft.util.ExceptionCollector;
import me.lucko.spark.paper.api.PaperClassLookup;
import io.papermc.paper.util.MCUtil;
import me.lucko.spark.paper.api.PaperScheduler;
import java.util.logging.Level;
import org.bukkit.Server;
import java.util.concurrent.ConcurrentLinkedQueue;
import me.lucko.spark.paper.api.PaperSparkModule;
import java.util.logging.Logger;

public final class SparksFly
{
    public static final String ID = "spark";
    public static final String COMMAND_NAME = "spark";
    private static final String PREFER_SPARK_PLUGIN_PROPERTY = "paper.preferSparkPlugin";
    private static final int SPARK_YELLOW = 16763194;
    private final Logger logger;
    private final PaperSparkModule spark;
    private final ConcurrentLinkedQueue<Runnable> mainThreadTaskQueue;
    private boolean enabled;
    private boolean disabledInConfigurationWarningLogged;
    
    public SparksFly(final Server server) {
        this.mainThreadTaskQueue = new ConcurrentLinkedQueue<Runnable>();
        (this.logger = Logger.getLogger("spark")).log(Level.INFO, "This server bundles the spark profiler. For more information please visit https://docs.papermc.io/paper/profiling");
        this.spark = new UniverseSparkPlugin(server, this.logger, new PaperScheduler() {
            @Override
            public void executeAsync(final Runnable runnable) {
                MCUtil.scheduleAsyncTask(this.catching(runnable, "asynchronous"));
            }
            
            @Override
            public void executeSync(final Runnable runnable) {
                SparksFly.this.mainThreadTaskQueue.offer(this.catching(runnable, "synchronous"));
            }
            
            private Runnable catching(final Runnable runnable, final String type) {
                return () -> {
                    try {
                        runnable.run();
                    }
                    catch (final Throwable t) {
                        SparksFly.this.logger.log(Level.SEVERE, "An exception was encountered while executing a " + type + " spark task", t);
                    }
                };
            }
        }, new PaperClassLookup(this) {
            @Override
            public Class<?> lookup(final String className) throws Exception {
                final ExceptionCollector<ClassNotFoundException> exceptions = new ExceptionCollector<ClassNotFoundException>();
                try {
                    return Class.forName(className);
                }
                catch (final ClassNotFoundException e) {
                    exceptions.add(e);
                    for (final ConfiguredPluginClassLoader loader : ((PaperPluginClassLoaderStorage)PaperClassLoaderStorage.instance()).getGlobalGroup().getClassLoaders()) {
                        try {
                            final Class<?> loadedClass = loader.loadClass(className, true, false, true);
                            if (loadedClass != null) {
                                return loadedClass;
                            }
                            continue;
                        }
                        catch (final ClassNotFoundException exception) {
                            exceptions.add(exception);
                        }
                    }
                    exceptions.throwIfPresent();
                    return null;
                }
            }
        });
    }
    
    public void executeMainThreadTasks() {
        Runnable task;
        while ((task = this.mainThreadTaskQueue.poll()) != null) {
            task.run();
        }
    }
    
    public void enableEarlyIfRequested() {
        if (!isPluginPreferred() && shouldEnableImmediately()) {
            this.enable();
        }
    }
    
    public void enableBeforePlugins() {
        if (!isPluginPreferred()) {
            this.enable();
        }
    }
    
    public void enableAfterPlugins(final Server server) {
        final boolean isPluginPreferred = isPluginPreferred();
        final boolean isPluginEnabled = isPluginEnabled(server);
        if (!isPluginPreferred || !isPluginEnabled) {
            if (isPluginPreferred && !this.enabled) {
                this.logger.log(Level.INFO, "The spark plugin has been preferred but was not loaded. The bundled spark profiler will enabled instead.");
            }
            this.enable();
        }
    }
    
    private void enable() {
        if (!this.enabled) {
            if (GlobalConfiguration.get().spark.enabled) {
                this.enabled = true;
                this.spark.enable();
            }
            else if (!this.disabledInConfigurationWarningLogged) {
                this.logger.log(Level.INFO, "The spark profiler will not be enabled because it is currently disabled in the configuration.");
                this.disabledInConfigurationWarningLogged = true;
            }
        }
    }
    
    public void disable() {
        if (this.enabled) {
            this.spark.disable();
            this.enabled = false;
        }
    }
    
    public void registerCommandBeforePlugins(final Server server) {
        if (!isPluginPreferred()) {
            this.registerCommand(server);
        }
    }
    
    public void registerCommandAfterPlugins(final Server server) {
        if ((!isPluginPreferred() || !isPluginEnabled(server)) && server.getCommandMap().getCommand("spark") == null) {
            this.registerCommand(server);
        }
    }
    
    private void registerCommand(final Server server) {
        server.getCommandMap().register("spark", "paper", new CommandImpl("spark", this.spark.getPermissions()));
    }
    
    public void tickStart() {
        this.spark.onServerTickStart();
    }
    
    public void tickEnd(final double duration) {
        this.spark.onServerTickEnd(duration);
    }
    
    void executeCommand(final CommandSender sender, final String[] args) {
        this.spark.executeCommand(sender, args);
    }
    
    List<String> tabComplete(final CommandSender sender, final String[] args) {
        return this.spark.tabComplete(sender, args);
    }
    
    public static boolean isPluginPreferred() {
        return Boolean.getBoolean("paper.preferSparkPlugin");
    }
    
    private static boolean isPluginEnabled(final Server server) {
        return server.getPluginManager().isPluginEnabled("spark");
    }
    
    private static boolean shouldEnableImmediately() {
        return GlobalConfiguration.get().spark.enableImmediately;
    }
    
    public static final class CommandImpl extends Command
    {
        CommandImpl(final String name, final Collection<String> permissions) {
            super(name);
            this.setPermission(String.join(";", permissions));
        }
        
        @Override
        public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
            final SparksFly spark = ((CraftServer)sender.getServer()).spark;
            if (spark.enabled) {
                spark.executeCommand(sender, args);
            }
            else {
                sender.sendMessage(Component.text("The spark profiler is currently disabled.", TextColor.color(16763194)));
            }
            return true;
        }
        
        @Override
        public List<String> tabComplete(final CommandSender sender, final String alias, final String[] args) throws IllegalArgumentException {
            final SparksFly spark = ((CraftServer)sender.getServer()).spark;
            if (spark.enabled) {
                return spark.tabComplete(sender, args);
            }
            return List.of();
        }
    }
}
