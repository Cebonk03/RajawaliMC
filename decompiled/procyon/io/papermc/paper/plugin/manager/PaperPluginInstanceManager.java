// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.manager;

import org.jetbrains.annotations.ApiStatus;
import com.google.common.graph.MutableGraph;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerPluginEnableDisableException;
import org.bukkit.Bukkit;
import org.bukkit.World;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import java.io.IOException;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.command.Command;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Event;
import org.bukkit.event.server.PluginEnableEvent;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.command.PluginCommandYamlParser;
import org.bukkit.plugin.PluginDescriptionFile;
import com.google.common.base.Preconditions;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.logging.Level;
import io.papermc.paper.plugin.provider.source.DirectoryProviderSource;
import io.papermc.paper.plugin.provider.source.FileArrayProviderSource;
import java.io.File;
import org.bukkit.plugin.UnknownDependencyException;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.strategy.PluginGraphCycleException;
import org.bukkit.plugin.InvalidPluginException;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.nio.file.Path;
import java.util.Iterator;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.plugin.entrypoint.dependency.SimpleMetaDependencyTree;
import com.google.common.graph.GraphBuilder;
import java.util.HashMap;
import java.util.ArrayList;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import org.bukkit.Server;
import org.bukkit.command.CommandMap;
import org.bukkit.plugin.PluginManager;
import java.util.Map;
import org.bukkit.plugin.Plugin;
import java.util.List;
import io.papermc.paper.plugin.provider.source.FileProviderSource;

class PaperPluginInstanceManager
{
    private static final FileProviderSource FILE_PROVIDER_SOURCE;
    private final List<Plugin> plugins;
    private final Map<String, Plugin> lookupNames;
    private final PluginManager pluginManager;
    private final CommandMap commandMap;
    private final Server server;
    private final MetaDependencyTree dependencyTree;
    
    public PaperPluginInstanceManager(final PluginManager pluginManager, final CommandMap commandMap, final Server server) {
        this.plugins = new ArrayList<Plugin>();
        this.lookupNames = new HashMap<String, Plugin>();
        this.dependencyTree = new SimpleMetaDependencyTree(GraphBuilder.directed().build());
        this.commandMap = commandMap;
        this.server = server;
        this.pluginManager = pluginManager;
    }
    
    @Nullable
    public Plugin getPlugin(@NotNull final String name) {
        return this.lookupNames.get(name.replace(' ', '_').toLowerCase(Locale.ENGLISH));
    }
    
    @NotNull
    public Plugin[] getPlugins() {
        return this.plugins.toArray(new Plugin[0]);
    }
    
    public boolean isPluginEnabled(@NotNull final String name) {
        final Plugin plugin = this.getPlugin(name);
        return this.isPluginEnabled(plugin);
    }
    
    public synchronized boolean isPluginEnabled(@Nullable final Plugin plugin) {
        return plugin != null && this.plugins.contains(plugin) && plugin.isEnabled();
    }
    
    public void loadPlugin(final Plugin provided) {
        final PluginMeta configuration = provided.getPluginMeta();
        this.plugins.add(provided);
        this.lookupNames.put(configuration.getName().toLowerCase(Locale.ENGLISH), provided);
        for (final String providedPlugin : configuration.getProvidedPlugins()) {
            this.lookupNames.putIfAbsent(providedPlugin.toLowerCase(Locale.ENGLISH), provided);
        }
        this.dependencyTree.add(configuration);
    }
    
    @Nullable
    public Plugin loadPlugin(@NotNull Path path) throws InvalidPluginException, UnknownDependencyException {
        final RuntimePluginEntrypointHandler<SingularRuntimePluginProviderStorage> runtimePluginEntrypointHandler = new RuntimePluginEntrypointHandler<SingularRuntimePluginProviderStorage>(new SingularRuntimePluginProviderStorage(this.dependencyTree));
        try {
            path = PaperPluginInstanceManager.FILE_PROVIDER_SOURCE.prepareContext(path);
            PaperPluginInstanceManager.FILE_PROVIDER_SOURCE.registerProviders((EntrypointHandler)runtimePluginEntrypointHandler, path);
        }
        catch (final IllegalArgumentException exception) {
            return null;
        }
        catch (final PluginGraphCycleException exception2) {
            throw new InvalidPluginException("Cannot import plugin that causes cyclic dependencies!");
        }
        catch (final Exception e) {
            throw new InvalidPluginException(e);
        }
        try {
            runtimePluginEntrypointHandler.enter(Entrypoint.PLUGIN);
        }
        catch (final Throwable e2) {
            throw new InvalidPluginException(e2);
        }
        return runtimePluginEntrypointHandler.getPluginProviderStorage().getSingleLoaded().orElseThrow(() -> new InvalidPluginException("Plugin didn't load any plugin providers?"));
    }
    
    @NotNull
    public Plugin[] loadPlugins(@NotNull final File[] files) {
        final RuntimePluginEntrypointHandler<MultiRuntimePluginProviderStorage> runtimePluginEntrypointHandler = new RuntimePluginEntrypointHandler<MultiRuntimePluginProviderStorage>(new MultiRuntimePluginProviderStorage(this.dependencyTree));
        try {
            final List<Path> paths = FileArrayProviderSource.INSTANCE.prepareContext(files);
            DirectoryProviderSource.INSTANCE.registerProviders((EntrypointHandler)runtimePluginEntrypointHandler, paths);
            runtimePluginEntrypointHandler.enter(Entrypoint.PLUGIN);
        }
        catch (final Exception e) {
            this.server.getLogger().log(Level.SEVERE, "Unknown error occurred while loading plugins through PluginManager.", e);
        }
        return runtimePluginEntrypointHandler.getPluginProviderStorage().getLoaded().toArray(new JavaPlugin[0]);
    }
    
    @NotNull
    public Plugin[] loadPlugins(@NotNull final Path directory) {
        Preconditions.checkArgument(Files.isDirectory(directory, new LinkOption[0]), (Object)"Directory must be a directory");
        final RuntimePluginEntrypointHandler<MultiRuntimePluginProviderStorage> runtimePluginEntrypointHandler = new RuntimePluginEntrypointHandler<MultiRuntimePluginProviderStorage>(new MultiRuntimePluginProviderStorage(this.dependencyTree));
        try {
            final List<Path> files = DirectoryProviderSource.INSTANCE.prepareContext(directory);
            DirectoryProviderSource.INSTANCE.registerProviders((EntrypointHandler)runtimePluginEntrypointHandler, files);
            runtimePluginEntrypointHandler.enter(Entrypoint.PLUGIN);
        }
        catch (final Exception e) {
            this.server.getLogger().log(Level.SEVERE, "Unknown error occurred while loading plugins through PluginManager.", e);
        }
        return runtimePluginEntrypointHandler.getPluginProviderStorage().getLoaded().toArray(new JavaPlugin[0]);
    }
    
    public void disablePlugins() {
        final Plugin[] plugins = this.getPlugins();
        for (int i = plugins.length - 1; i >= 0; --i) {
            this.disablePlugin(plugins[i]);
        }
    }
    
    public void clearPlugins() {
        synchronized (this) {
            this.disablePlugins();
            this.plugins.clear();
            this.lookupNames.clear();
        }
    }
    
    public synchronized void enablePlugin(@NotNull final Plugin plugin) {
        if (plugin.isEnabled()) {
            return;
        }
        if (plugin.getPluginMeta() instanceof PluginDescriptionFile) {
            final List<Command> bukkitCommands = PluginCommandYamlParser.parse(plugin);
            if (!bukkitCommands.isEmpty()) {
                this.commandMap.registerAll(plugin.getPluginMeta().getName(), bukkitCommands);
            }
        }
        try {
            String enableMsg = "Enabling " + plugin.getPluginMeta().getDisplayName();
            final PluginMeta pluginMeta = plugin.getPluginMeta();
            if (pluginMeta instanceof final PluginDescriptionFile descriptionFile) {
                if (CraftMagicNumbers.isLegacy(descriptionFile)) {
                    enableMsg = enableMsg;
                }
            }
            plugin.getLogger().info(enableMsg);
            final JavaPlugin jPlugin = (JavaPlugin)plugin;
            final ClassLoader classLoader2 = jPlugin.getClass().getClassLoader();
            if (classLoader2 instanceof final ConfiguredPluginClassLoader classLoader) {
                if (PaperClassLoaderStorage.instance().registerUnsafePlugin(classLoader)) {
                    this.server.getLogger().log(Level.WARNING, "Enabled plugin with unregistered ConfiguredPluginClassLoader " + plugin.getPluginMeta().getDisplayName());
                }
            }
            try {
                jPlugin.setEnabled(true);
            }
            catch (final Throwable ex) {
                this.server.getLogger().log(Level.SEVERE, "Error occurred while enabling " + plugin.getPluginMeta().getDisplayName() + " (Is it up to date?)", ex);
                this.server.getPluginManager().disablePlugin(jPlugin);
                return;
            }
            this.server.getPluginManager().callEvent(new PluginEnableEvent(plugin));
        }
        catch (final Throwable ex2) {
            this.handlePluginException("Error occurred (in the plugin loader) while enabling " + plugin.getPluginMeta().getDisplayName() + " (Is it up to date?)", ex2, plugin);
        }
        HandlerList.bakeAll();
    }
    
    public synchronized void disablePlugin(@NotNull final Plugin plugin) {
        if (!(plugin instanceof JavaPlugin)) {
            throw new IllegalArgumentException("Only expects java plugins.");
        }
        final JavaPlugin javaPlugin = (JavaPlugin)plugin;
        if (!plugin.isEnabled()) {
            return;
        }
        final String pluginName = plugin.getPluginMeta().getDisplayName();
        try {
            plugin.getLogger().info("Disabling %s".formatted(pluginName));
            this.server.getPluginManager().callEvent(new PluginDisableEvent(plugin));
            try {
                javaPlugin.setEnabled(false);
            }
            catch (final Throwable ex) {
                this.server.getLogger().log(Level.SEVERE, "Error occurred while disabling " + pluginName, ex);
            }
            final ClassLoader classLoader = plugin.getClass().getClassLoader();
            if (classLoader instanceof final ConfiguredPluginClassLoader configuredPluginClassLoader) {
                try {
                    configuredPluginClassLoader.close();
                }
                catch (final IOException ex2) {
                    this.server.getLogger().log(Level.WARNING, "Error closing the classloader for '" + pluginName, (Throwable)ex2);
                }
                PaperClassLoaderStorage.instance().unregisterClassloader(configuredPluginClassLoader);
            }
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while disabling " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            this.server.getScheduler().cancelTasks(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while cancelling tasks for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            this.server.getGlobalRegionScheduler().cancelTasks(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while cancelling global tasks for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            this.server.getAsyncScheduler().cancelTasks(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while cancelling async tasks for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            this.server.getServicesManager().unregisterAll(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while unregistering services for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            HandlerList.unregisterAll(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while unregistering events for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            LifecycleEventRunner.INSTANCE.unregisterAllEventHandlersFor(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while unregistering lifecycle event handlers for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            this.server.getMessenger().unregisterIncomingPluginChannel(plugin);
            this.server.getMessenger().unregisterOutgoingPluginChannel(plugin);
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while unregistering plugin channels for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
        try {
            if (!this.server.isStopping()) {
                for (final World world : this.server.getWorlds()) {
                    world.removePluginChunkTickets(plugin);
                }
            }
        }
        catch (final Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while removing chunk tickets for " + pluginName + " (Is it up to date?)", ex, plugin);
        }
    }
    
    private void handlePluginException(final String msg, final Throwable ex, final Plugin plugin) {
        Bukkit.getServer().getLogger().log(Level.SEVERE, msg, ex);
        this.pluginManager.callEvent(new ServerExceptionEvent(new ServerPluginEnableDisableException(msg, ex, plugin)));
    }
    
    public boolean isTransitiveDepend(@NotNull final PluginMeta plugin, @NotNull final PluginMeta depend) {
        return this.dependencyTree.isTransitiveDependency(plugin, depend);
    }
    
    public boolean hasDependency(final String pluginIdentifier) {
        return this.getPlugin(pluginIdentifier) != null;
    }
    
    @ApiStatus.Internal
    public MutableGraph<String> getDependencyGraph() {
        return this.dependencyTree.getGraph();
    }
    
    static {
        FILE_PROVIDER_SOURCE = new FileProviderSource(xva$0 -> "File '%s'".formatted(xva$0));
    }
}
