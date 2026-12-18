package io.papermc.paper.plugin.manager;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerPluginEnableDisableException;
import com.google.common.base.Preconditions;
import com.google.common.graph.GraphBuilder;
import com.google.common.graph.MutableGraph;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.dependency.SimpleMetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.strategy.PluginGraphCycleException;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import io.papermc.paper.plugin.provider.source.DirectoryProviderSource;
import io.papermc.paper.plugin.provider.source.FileArrayProviderSource;
import io.papermc.paper.plugin.provider.source.FileProviderSource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommandYamlParser;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.event.HandlerList;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.UnknownDependencyException;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

class PaperPluginInstanceManager {
   private static final FileProviderSource FILE_PROVIDER_SOURCE = new FileProviderSource(xva$0 -> "File '%s'".formatted(xva$0));
   private final List<Plugin> plugins = new ArrayList<>();
   private final Map<String, Plugin> lookupNames = new HashMap<>();
   private final PluginManager pluginManager;
   private final CommandMap commandMap;
   private final Server server;
   private final MetaDependencyTree dependencyTree = new SimpleMetaDependencyTree(GraphBuilder.directed().build());

   public PaperPluginInstanceManager(PluginManager pluginManager, CommandMap commandMap, Server server) {
      this.commandMap = commandMap;
      this.server = server;
      this.pluginManager = pluginManager;
   }

   @Nullable
   public Plugin getPlugin(@NotNull String name) {
      return this.lookupNames.get(name.replace(' ', '_').toLowerCase(Locale.ENGLISH));
   }

   @NotNull
   public Plugin[] getPlugins() {
      return this.plugins.toArray(new Plugin[0]);
   }

   public boolean isPluginEnabled(@NotNull String name) {
      Plugin plugin = this.getPlugin(name);
      return this.isPluginEnabled(plugin);
   }

   public synchronized boolean isPluginEnabled(@Nullable Plugin plugin) {
      return plugin != null && this.plugins.contains(plugin) ? plugin.isEnabled() : false;
   }

   public void loadPlugin(Plugin provided) {
      PluginMeta configuration = provided.getPluginMeta();
      this.plugins.add(provided);
      this.lookupNames.put(configuration.getName().toLowerCase(Locale.ENGLISH), provided);

      for (String providedPlugin : configuration.getProvidedPlugins()) {
         this.lookupNames.putIfAbsent(providedPlugin.toLowerCase(Locale.ENGLISH), provided);
      }

      this.dependencyTree.add(configuration);
   }

   @Nullable
   public Plugin loadPlugin(@NotNull Path path) throws InvalidPluginException, UnknownDependencyException {
      RuntimePluginEntrypointHandler<SingularRuntimePluginProviderStorage> runtimePluginEntrypointHandler = new RuntimePluginEntrypointHandler<>(
         new SingularRuntimePluginProviderStorage(this.dependencyTree)
      );

      try {
         path = FILE_PROVIDER_SOURCE.prepareContext(path);
         FILE_PROVIDER_SOURCE.registerProviders(runtimePluginEntrypointHandler, path);
      } catch (IllegalArgumentException exception) {
         return null;
      } catch (PluginGraphCycleException exception) {
         throw new InvalidPluginException("Cannot import plugin that causes cyclic dependencies!");
      } catch (Exception e) {
         throw new InvalidPluginException(e);
      }

      try {
         runtimePluginEntrypointHandler.enter(Entrypoint.PLUGIN);
      } catch (Throwable e) {
         throw new InvalidPluginException(e);
      }

      return runtimePluginEntrypointHandler.getPluginProviderStorage()
         .getSingleLoaded()
         .orElseThrow(() -> new InvalidPluginException("Plugin didn't load any plugin providers?"));
   }

   @NotNull
   public Plugin[] loadPlugins(@NotNull File[] files) {
      RuntimePluginEntrypointHandler<MultiRuntimePluginProviderStorage> runtimePluginEntrypointHandler = new RuntimePluginEntrypointHandler<>(
         new MultiRuntimePluginProviderStorage(this.dependencyTree)
      );

      try {
         List<Path> paths = FileArrayProviderSource.INSTANCE.prepareContext(files);
         DirectoryProviderSource.INSTANCE.registerProviders(runtimePluginEntrypointHandler, paths);
         runtimePluginEntrypointHandler.enter(Entrypoint.PLUGIN);
      } catch (Exception e) {
         this.server.getLogger().log(Level.SEVERE, "Unknown error occurred while loading plugins through PluginManager.", e);
      }

      return runtimePluginEntrypointHandler.getPluginProviderStorage().getLoaded().toArray(new JavaPlugin[0]);
   }

   @NotNull
   public Plugin[] loadPlugins(@NotNull Path directory) {
      Preconditions.checkArgument(Files.isDirectory(directory), "Directory must be a directory");
      RuntimePluginEntrypointHandler<MultiRuntimePluginProviderStorage> runtimePluginEntrypointHandler = new RuntimePluginEntrypointHandler<>(
         new MultiRuntimePluginProviderStorage(this.dependencyTree)
      );

      try {
         List<Path> files = DirectoryProviderSource.INSTANCE.prepareContext(directory);
         DirectoryProviderSource.INSTANCE.registerProviders(runtimePluginEntrypointHandler, files);
         runtimePluginEntrypointHandler.enter(Entrypoint.PLUGIN);
      } catch (Exception e) {
         this.server.getLogger().log(Level.SEVERE, "Unknown error occurred while loading plugins through PluginManager.", e);
      }

      return runtimePluginEntrypointHandler.getPluginProviderStorage().getLoaded().toArray(new JavaPlugin[0]);
   }

   public void disablePlugins() {
      Plugin[] plugins = this.getPlugins();

      for (int i = plugins.length - 1; i >= 0; i--) {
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

   public synchronized void enablePlugin(@NotNull Plugin plugin) {
      if (!plugin.isEnabled()) {
         if (plugin.getPluginMeta() instanceof PluginDescriptionFile) {
            List<Command> bukkitCommands = PluginCommandYamlParser.parse(plugin);
            if (!bukkitCommands.isEmpty()) {
               this.commandMap.registerAll(plugin.getPluginMeta().getName(), bukkitCommands);
            }
         }

         try {
            String enableMsg = "Enabling " + plugin.getPluginMeta().getDisplayName();
            if (plugin.getPluginMeta() instanceof PluginDescriptionFile descriptionFile && CraftMagicNumbers.isLegacy(descriptionFile)) {
               enableMsg = enableMsg + "*";
            }

            plugin.getLogger().info(enableMsg);
            JavaPlugin jPlugin = (JavaPlugin)plugin;
            if (jPlugin.getClass().getClassLoader() instanceof ConfiguredPluginClassLoader classLoader
               && PaperClassLoaderStorage.instance().registerUnsafePlugin(classLoader)) {
               this.server
                  .getLogger()
                  .log(Level.WARNING, "Enabled plugin with unregistered ConfiguredPluginClassLoader " + plugin.getPluginMeta().getDisplayName());
            }

            try {
               jPlugin.setEnabled(true);
            } catch (Throwable ex) {
               this.server
                  .getLogger()
                  .log(Level.SEVERE, "Error occurred while enabling " + plugin.getPluginMeta().getDisplayName() + " (Is it up to date?)", ex);
               this.server.getPluginManager().disablePlugin(jPlugin);
               return;
            }

            this.server.getPluginManager().callEvent(new PluginEnableEvent(plugin));
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while enabling " + plugin.getPluginMeta().getDisplayName() + " (Is it up to date?)", ex, plugin
            );
         }

         HandlerList.bakeAll();
      }
   }

   public synchronized void disablePlugin(@NotNull Plugin plugin) {
      if (!(plugin instanceof JavaPlugin javaPlugin)) {
         throw new IllegalArgumentException("Only expects java plugins.");
      } else if (plugin.isEnabled()) {
         String pluginName = plugin.getPluginMeta().getDisplayName();

         try {
            plugin.getLogger().info("Disabling %s".formatted(pluginName));
            this.server.getPluginManager().callEvent(new PluginDisableEvent(plugin));

            try {
               javaPlugin.setEnabled(false);
            } catch (Throwable ex) {
               this.server.getLogger().log(Level.SEVERE, "Error occurred while disabling " + pluginName, ex);
            }

            if (plugin.getClass().getClassLoader() instanceof ConfiguredPluginClassLoader configuredPluginClassLoader) {
               try {
                  configuredPluginClassLoader.close();
               } catch (IOException ex) {
                  this.server.getLogger().log(Level.WARNING, "Error closing the classloader for '" + pluginName + "'", ex);
               }

               PaperClassLoaderStorage.instance().unregisterClassloader(configuredPluginClassLoader);
            }
         } catch (Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while disabling " + pluginName + " (Is it up to date?)", ex, plugin);
         }

         try {
            this.server.getScheduler().cancelTasks(plugin);
         } catch (Throwable ex) {
            this.handlePluginException("Error occurred (in the plugin loader) while cancelling tasks for " + pluginName + " (Is it up to date?)", ex, plugin);
         }

         try {
            this.server.getGlobalRegionScheduler().cancelTasks(plugin);
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while cancelling global tasks for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }

         try {
            this.server.getAsyncScheduler().cancelTasks(plugin);
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while cancelling async tasks for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }

         try {
            this.server.getServicesManager().unregisterAll(plugin);
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while unregistering services for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }

         try {
            HandlerList.unregisterAll(plugin);
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while unregistering events for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }

         try {
            LifecycleEventRunner.INSTANCE.unregisterAllEventHandlersFor(plugin);
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while unregistering lifecycle event handlers for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }

         try {
            this.server.getMessenger().unregisterIncomingPluginChannel(plugin);
            this.server.getMessenger().unregisterOutgoingPluginChannel(plugin);
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while unregistering plugin channels for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }

         try {
            if (!this.server.isStopping()) {
               for (World world : this.server.getWorlds()) {
                  world.removePluginChunkTickets(plugin);
               }
            }
         } catch (Throwable ex) {
            this.handlePluginException(
               "Error occurred (in the plugin loader) while removing chunk tickets for " + pluginName + " (Is it up to date?)", ex, plugin
            );
         }
      }
   }

   private void handlePluginException(String msg, Throwable ex, Plugin plugin) {
      Bukkit.getServer().getLogger().log(Level.SEVERE, msg, ex);
      this.pluginManager.callEvent(new ServerExceptionEvent(new ServerPluginEnableDisableException(msg, ex, plugin)));
   }

   public boolean isTransitiveDepend(@NotNull PluginMeta plugin, @NotNull PluginMeta depend) {
      return this.dependencyTree.isTransitiveDependency(plugin, depend);
   }

   public boolean hasDependency(String pluginIdentifier) {
      return this.getPlugin(pluginIdentifier) != null;
   }

   @Internal
   public MutableGraph<String> getDependencyGraph() {
      return this.dependencyTree.getGraph();
   }
}
