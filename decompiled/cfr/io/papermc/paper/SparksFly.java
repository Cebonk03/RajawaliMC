/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import com.universeprojects.spark.UniverseSparkPlugin;
import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.plugin.entrypoint.classloader.group.PaperPluginClassLoaderStorage;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import io.papermc.paper.util.MCUtil;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import me.lucko.spark.paper.api.PaperClassLookup;
import me.lucko.spark.paper.api.PaperScheduler;
import me.lucko.spark.paper.api.PaperSparkModule;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.util.ExceptionCollector;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;

public final class SparksFly {
    public static final String ID = "spark";
    public static final String COMMAND_NAME = "spark";
    private static final String PREFER_SPARK_PLUGIN_PROPERTY = "paper.preferSparkPlugin";
    private static final int SPARK_YELLOW = 16763194;
    private final Logger logger;
    private final PaperSparkModule spark;
    private final ConcurrentLinkedQueue<Runnable> mainThreadTaskQueue = new ConcurrentLinkedQueue();
    private boolean enabled;
    private boolean disabledInConfigurationWarningLogged;
    private static transient /* synthetic */ String TEHOKDnWIX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SparksFly(Server server) {
        this.logger = Logger.getLogger("spark");
        this.logger.log(Level.INFO, "This server bundles the spark profiler. For more information please visit https://docs.papermc.io/paper/profiling");
        this.spark = new UniverseSparkPlugin(server, this.logger, new PaperScheduler(){
            private static transient /* synthetic */ String xdvYITkNSv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void executeAsync(Runnable runnable) {
                MCUtil.scheduleAsyncTask(this.catching(runnable, "asynchronous"));
            }

            @Override
            public void executeSync(Runnable runnable) {
                SparksFly.this.mainThreadTaskQueue.offer(this.catching(runnable, "synchronous"));
            }

            private Runnable catching(Runnable runnable, String type) {
                return () -> {
                    try {
                        runnable.run();
                    }
                    catch (Throwable t) {
                        SparksFly.this.logger.log(Level.SEVERE, "An exception was encountered while executing a " + type + " spark task", t);
                    }
                };
            }
        }, new PaperClassLookup(this){
            private static transient /* synthetic */ String RyEfGDpCzF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Class<?> lookup(String className) throws Exception {
                ExceptionCollector<ClassNotFoundException> exceptions = new ExceptionCollector<ClassNotFoundException>();
                try {
                    return Class.forName(className);
                }
                catch (ClassNotFoundException e) {
                    exceptions.add(e);
                    for (ConfiguredPluginClassLoader loader : ((PaperPluginClassLoaderStorage)PaperClassLoaderStorage.instance()).getGlobalGroup().getClassLoaders()) {
                        try {
                            Class<?> loadedClass = loader.loadClass(className, true, false, true);
                            if (loadedClass == null) continue;
                            return loadedClass;
                        }
                        catch (ClassNotFoundException exception) {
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
        if (!SparksFly.isPluginPreferred() && SparksFly.shouldEnableImmediately()) {
            this.enable();
        }
    }

    public void enableBeforePlugins() {
        if (!SparksFly.isPluginPreferred()) {
            this.enable();
        }
    }

    public void enableAfterPlugins(Server server) {
        boolean isPluginPreferred = SparksFly.isPluginPreferred();
        boolean isPluginEnabled = SparksFly.isPluginEnabled(server);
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
            } else if (!this.disabledInConfigurationWarningLogged) {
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

    public void registerCommandBeforePlugins(Server server) {
        if (!SparksFly.isPluginPreferred()) {
            this.registerCommand(server);
        }
    }

    public void registerCommandAfterPlugins(Server server) {
        if (!(SparksFly.isPluginPreferred() && SparksFly.isPluginEnabled(server) || server.getCommandMap().getCommand("spark") != null)) {
            this.registerCommand(server);
        }
    }

    private void registerCommand(Server server) {
        server.getCommandMap().register("spark", "paper", new CommandImpl("spark", this.spark.getPermissions()));
    }

    public void tickStart() {
        this.spark.onServerTickStart();
    }

    public void tickEnd(double duration) {
        this.spark.onServerTickEnd(duration);
    }

    void executeCommand(CommandSender sender, String[] args) {
        this.spark.executeCommand(sender, args);
    }

    List<String> tabComplete(CommandSender sender, String[] args) {
        return this.spark.tabComplete(sender, args);
    }

    public static boolean isPluginPreferred() {
        return Boolean.getBoolean(PREFER_SPARK_PLUGIN_PROPERTY);
    }

    private static boolean isPluginEnabled(Server server) {
        return server.getPluginManager().isPluginEnabled("spark");
    }

    private static boolean shouldEnableImmediately() {
        return GlobalConfiguration.get().spark.enableImmediately;
    }

    public static final class CommandImpl
    extends Command {
        private static transient /* synthetic */ String PKvpZNaeuT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        CommandImpl(String name, Collection<String> permissions) {
            super(name);
            this.setPermission(String.join((CharSequence)";", permissions));
        }

        @Override
        public boolean execute(CommandSender sender, String commandLabel, String[] args) {
            SparksFly spark = ((CraftServer)sender.getServer()).spark;
            if (spark.enabled) {
                spark.executeCommand(sender, args);
            } else {
                sender.sendMessage(Component.text("The spark profiler is currently disabled.", TextColor.color(16763194)));
            }
            return true;
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
            SparksFly spark = ((CraftServer)sender.getServer()).spark;
            if (spark.enabled) {
                return spark.tabComplete(sender, args);
            }
            return List.of();
        }
    }
}

