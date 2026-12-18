package io.papermc.paper.command.subcommands;

import com.google.common.graph.GraphBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import io.papermc.paper.command.PaperSubcommand;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.entrypoint.classloader.group.LockingClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.classloader.group.PaperPluginClassLoaderStorage;
import io.papermc.paper.plugin.entrypoint.classloader.group.SimpleListPluginClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.classloader.group.SpigotPluginClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.classloader.group.StaticPluginClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.dependency.SimpleMetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import io.papermc.paper.plugin.entrypoint.strategy.modern.ModernPluginLoadingStrategy;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.storage.ConfiguredProviderStorage;
import io.papermc.paper.plugin.storage.ProviderStorage;
import java.io.PrintStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class DumpPluginsCommand implements PaperSubcommand {
   private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");

   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      this.dumpPlugins(sender, args);
      return true;
   }

   private void dumpPlugins(CommandSender sender, String[] args) {
      Path parent = Path.of("debug");
      Path path = parent.resolve("plugin-info-" + FORMATTER.format(LocalDateTime.now()) + ".json");

      try {
         Files.createDirectories(parent);
         Files.createFile(path);
         sender.sendMessage(
            ((TextComponent)Component.text("Writing plugin information into directory", NamedTextColor.GREEN).appendSpace())
               .append(
                  ((TextComponent)Component.text(parent.toString(), NamedTextColor.WHITE)
                        .hoverEvent(Component.text("Click to copy the full path of debug directory", NamedTextColor.WHITE)))
                     .clickEvent(ClickEvent.copyToClipboard(parent.toAbsolutePath().toString()))
               )
         );
         JsonObject data = this.writeDebug();
         StringWriter stringWriter = new StringWriter();
         JsonWriter jsonWriter = new JsonWriter(stringWriter);
         jsonWriter.setIndent(" ");
         jsonWriter.setStrictness(Strictness.STRICT);
         Streams.write(data, jsonWriter);

         try (PrintStream out = new PrintStream(Files.newOutputStream(path), false, StandardCharsets.UTF_8)) {
            out.print(stringWriter);
         }

         sender.sendMessage(
            ((TextComponent)Component.text("Successfully written plugin debug information into", NamedTextColor.GREEN).appendSpace())
               .append(
                  ((TextComponent)Component.text(path.toString(), NamedTextColor.WHITE)
                        .hoverEvent(Component.text("Click to copy the full path of the file", NamedTextColor.WHITE)))
                     .clickEvent(ClickEvent.copyToClipboard(path.toAbsolutePath().toString()))
               )
         );
      } catch (Throwable e) {
         sender.sendMessage(Component.text("Failed to write plugin information! See the console for more info.", NamedTextColor.RED));
         MinecraftServer.LOGGER.warn("Error occurred while dumping plugin info", e);
      }
   }

   private JsonObject writeDebug() {
      JsonObject root = new JsonObject();
      if (ConfiguredProviderStorage.LEGACY_PLUGIN_LOADING) {
         root.addProperty("legacy-loading-strategy", true);
      }

      this.writeProviders(root);
      this.writePlugins(root);
      this.writeClassloaders(root);
      return root;
   }

   private void writeProviders(JsonObject root) {
      JsonObject rootProviders = new JsonObject();
      root.add("providers", rootProviders);

      for (Entry<Entrypoint<?>, ProviderStorage<?>> entry : LaunchEntryPointHandler.INSTANCE.getStorage().entrySet()) {
         JsonObject entrypoint = new JsonObject();
         JsonArray providers = new JsonArray();
         entrypoint.add("providers", providers);
         List<PluginProvider<Object>> pluginProviders = new ArrayList<>();

         for (PluginProvider<?> provider : entry.getValue().getRegisteredProviders()) {
            JsonObject providerObj = new JsonObject();
            providerObj.addProperty("name", provider.getMeta().getName());
            providerObj.addProperty("version", provider.getMeta().getVersion());
            providerObj.addProperty("dependencies", provider.getMeta().getPluginDependencies().toString());
            providerObj.addProperty("soft-dependencies", provider.getMeta().getPluginSoftDependencies().toString());
            providerObj.addProperty("load-before", provider.getMeta().getLoadBeforePlugins().toString());
            providers.add(providerObj);
            pluginProviders.add((PluginProvider<Object>)provider);
         }

         final JsonArray loadOrder = new JsonArray();
         entrypoint.add("load-order", loadOrder);
         ModernPluginLoadingStrategy<Object> modernPluginLoadingStrategy = new ModernPluginLoadingStrategy<>(new ProviderConfiguration<Object>() {
            @Override
            public void applyContext(PluginProvider<Object> provider, DependencyContext dependencyContext) {
            }

            @Override
            public boolean load(PluginProvider<Object> provider, Object provided) {
               return true;
            }

            @Override
            public boolean preloadProvider(PluginProvider<Object> provider) {
               loadOrder.add(provider.getMeta().getName());
               return false;
            }
         });
         modernPluginLoadingStrategy.loadProviders(pluginProviders, new SimpleMetaDependencyTree(GraphBuilder.directed().build()));
         rootProviders.add(entry.getKey().getDebugName(), entrypoint);
      }
   }

   private void writePlugins(JsonObject root) {
      JsonArray rootPlugins = new JsonArray();
      root.add("plugins", rootPlugins);

      for (Plugin plugin : PaperPluginManagerImpl.getInstance().getPlugins()) {
         rootPlugins.add(plugin.toString());
      }
   }

   private void writeClassloaders(JsonObject root) {
      JsonObject classLoadersRoot = new JsonObject();
      root.add("classloaders", classLoadersRoot);
      PaperPluginClassLoaderStorage storage = (PaperPluginClassLoaderStorage)PaperClassLoaderStorage.instance();
      classLoadersRoot.addProperty("global", storage.getGlobalGroup().toString());
      classLoadersRoot.addProperty("dependency_graph", PaperPluginManagerImpl.getInstance().getInstanceManagerGraph().toString());
      JsonArray array = new JsonArray();
      classLoadersRoot.add("children", array);

      for (PluginClassLoaderGroup group : storage.getGroups()) {
         array.add(this.writeClassloader(group));
      }
   }

   private JsonObject writeClassloader(PluginClassLoaderGroup group) {
      JsonObject classLoadersRoot = new JsonObject();
      if (group instanceof SimpleListPluginClassLoaderGroup listGroup) {
         JsonArray array = new JsonArray();
         classLoadersRoot.addProperty("main", listGroup.toString());
         if (group instanceof StaticPluginClassLoaderGroup staticPluginClassLoaderGroup) {
            classLoadersRoot.addProperty("plugin-holder", staticPluginClassLoaderGroup.getPluginClassloader().toString());
         } else if (group instanceof SpigotPluginClassLoaderGroup spigotPluginClassLoaderGroup) {
            classLoadersRoot.addProperty("plugin-holder", spigotPluginClassLoaderGroup.getPluginClassLoader().toString());
         }

         classLoadersRoot.add("children", array);

         for (ConfiguredPluginClassLoader innerGroup : listGroup.getClassLoaders()) {
            array.add(this.writeClassloader(innerGroup));
         }
      } else {
         if (group instanceof LockingClassLoaderGroup locking) {
            return this.writeClassloader(locking.getParent());
         }

         classLoadersRoot.addProperty("raw", group.toString());
      }

      return classLoadersRoot;
   }

   private JsonElement writeClassloader(ConfiguredPluginClassLoader innerGroup) {
      return new JsonPrimitive(innerGroup.toString());
   }
}
