// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import com.google.gson.JsonPrimitive;
import io.papermc.paper.plugin.entrypoint.classloader.group.LockingClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import io.papermc.paper.plugin.entrypoint.classloader.group.SpigotPluginClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.classloader.group.StaticPluginClassLoaderGroup;
import io.papermc.paper.plugin.entrypoint.classloader.group.SimpleListPluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup;
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage;
import io.papermc.paper.plugin.entrypoint.classloader.group.PaperPluginClassLoaderStorage;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;
import java.util.List;
import java.util.Iterator;
import io.papermc.paper.plugin.entrypoint.dependency.MetaDependencyTree;
import io.papermc.paper.plugin.entrypoint.dependency.SimpleMetaDependencyTree;
import com.google.common.graph.GraphBuilder;
import io.papermc.paper.plugin.entrypoint.strategy.modern.ModernPluginLoadingStrategy;
import io.papermc.paper.plugin.provider.entrypoint.DependencyContext;
import io.papermc.paper.plugin.entrypoint.strategy.ProviderConfiguration;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.ArrayList;
import com.google.gson.JsonArray;
import io.papermc.paper.plugin.storage.ProviderStorage;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import java.util.Map;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.storage.ConfiguredProviderStorage;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.OpenOption;
import com.google.gson.JsonElement;
import com.google.gson.internal.Streams;
import com.google.gson.Strictness;
import java.io.Writer;
import com.google.gson.stream.JsonWriter;
import java.io.StringWriter;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDateTime;
import java.nio.file.Path;
import org.bukkit.command.CommandSender;
import java.time.format.DateTimeFormatter;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class DumpPluginsCommand implements PaperSubcommand
{
    private static final DateTimeFormatter FORMATTER;
    
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        this.dumpPlugins(sender, args);
        return true;
    }
    
    private void dumpPlugins(final CommandSender sender, final String[] args) {
        final Path parent = Path.of("debug", new String[0]);
        final Path path = parent.resolve("plugin-info-" + DumpPluginsCommand.FORMATTER.format(LocalDateTime.now()) + ".json");
        try {
            Files.createDirectories(parent, (FileAttribute<?>[])new FileAttribute[0]);
            Files.createFile(path, (FileAttribute<?>[])new FileAttribute[0]);
            sender.sendMessage(Component.text("Writing plugin information into directory", NamedTextColor.GREEN).appendSpace().append(Component.text(parent.toString(), NamedTextColor.WHITE).hoverEvent((HoverEventSource<?>)Component.text("Click to copy the full path of debug directory", NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(parent.toAbsolutePath().toString()))));
            final JsonObject data = this.writeDebug();
            final StringWriter stringWriter = new StringWriter();
            final JsonWriter jsonWriter = new JsonWriter(stringWriter);
            jsonWriter.setIndent(" ");
            jsonWriter.setStrictness(Strictness.STRICT);
            Streams.write(data, jsonWriter);
            try (final PrintStream out = new PrintStream(Files.newOutputStream(path, new OpenOption[0]), false, StandardCharsets.UTF_8)) {
                out.print(stringWriter);
            }
            sender.sendMessage(Component.text("Successfully written plugin debug information into", NamedTextColor.GREEN).appendSpace().append(Component.text(path.toString(), NamedTextColor.WHITE).hoverEvent((HoverEventSource<?>)Component.text("Click to copy the full path of the file", NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(path.toAbsolutePath().toString()))));
        }
        catch (final Throwable e) {
            sender.sendMessage(Component.text("Failed to write plugin information! See the console for more info.", NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping plugin info", e);
        }
    }
    
    private JsonObject writeDebug() {
        final JsonObject root = new JsonObject();
        if (ConfiguredProviderStorage.LEGACY_PLUGIN_LOADING) {
            root.addProperty("legacy-loading-strategy", true);
        }
        this.writeProviders(root);
        this.writePlugins(root);
        this.writeClassloaders(root);
        return root;
    }
    
    private void writeProviders(final JsonObject root) {
        final JsonObject rootProviders = new JsonObject();
        root.add("providers", rootProviders);
        for (final Map.Entry<Entrypoint<?>, ProviderStorage<?>> entry : LaunchEntryPointHandler.INSTANCE.getStorage().entrySet()) {
            final JsonObject entrypoint = new JsonObject();
            final JsonArray providers = new JsonArray();
            entrypoint.add("providers", providers);
            final List<PluginProvider<Object>> pluginProviders = new ArrayList<PluginProvider<Object>>();
            for (final PluginProvider<?> provider : entry.getValue().getRegisteredProviders()) {
                final JsonObject providerObj = new JsonObject();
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
            final ModernPluginLoadingStrategy<Object> modernPluginLoadingStrategy = new ModernPluginLoadingStrategy<Object>(new ProviderConfiguration<Object>(this) {
                @Override
                public void applyContext(final PluginProvider<Object> provider, final DependencyContext dependencyContext) {
                }
                
                @Override
                public boolean load(final PluginProvider<Object> provider, final Object provided) {
                    return true;
                }
                
                @Override
                public boolean preloadProvider(final PluginProvider<Object> provider) {
                    loadOrder.add(provider.getMeta().getName());
                    return false;
                }
            });
            modernPluginLoadingStrategy.loadProviders(pluginProviders, new SimpleMetaDependencyTree(GraphBuilder.directed().build()));
            rootProviders.add(entry.getKey().getDebugName(), entrypoint);
        }
    }
    
    private void writePlugins(final JsonObject root) {
        final JsonArray rootPlugins = new JsonArray();
        root.add("plugins", rootPlugins);
        for (final Plugin plugin : PaperPluginManagerImpl.getInstance().getPlugins()) {
            rootPlugins.add(plugin.toString());
        }
    }
    
    private void writeClassloaders(final JsonObject root) {
        final JsonObject classLoadersRoot = new JsonObject();
        root.add("classloaders", classLoadersRoot);
        final PaperPluginClassLoaderStorage storage = (PaperPluginClassLoaderStorage)PaperClassLoaderStorage.instance();
        classLoadersRoot.addProperty("global", storage.getGlobalGroup().toString());
        classLoadersRoot.addProperty("dependency_graph", PaperPluginManagerImpl.getInstance().getInstanceManagerGraph().toString());
        final JsonArray array = new JsonArray();
        classLoadersRoot.add("children", array);
        for (final PluginClassLoaderGroup group : storage.getGroups()) {
            array.add(this.writeClassloader(group));
        }
    }
    
    private JsonObject writeClassloader(final PluginClassLoaderGroup group) {
        final JsonObject classLoadersRoot = new JsonObject();
        if (group instanceof final SimpleListPluginClassLoaderGroup listGroup) {
            final JsonArray array = new JsonArray();
            classLoadersRoot.addProperty("main", listGroup.toString());
            if (group instanceof final StaticPluginClassLoaderGroup staticPluginClassLoaderGroup) {
                classLoadersRoot.addProperty("plugin-holder", staticPluginClassLoaderGroup.getPluginClassloader().toString());
            }
            else if (group instanceof final SpigotPluginClassLoaderGroup spigotPluginClassLoaderGroup) {
                classLoadersRoot.addProperty("plugin-holder", spigotPluginClassLoaderGroup.getPluginClassLoader().toString());
            }
            classLoadersRoot.add("children", array);
            for (final ConfiguredPluginClassLoader innerGroup : listGroup.getClassLoaders()) {
                array.add(this.writeClassloader(innerGroup));
            }
        }
        else {
            if (group instanceof final LockingClassLoaderGroup locking) {
                return this.writeClassloader(locking.getParent());
            }
            classLoadersRoot.addProperty("raw", group.toString());
        }
        return classLoadersRoot;
    }
    
    private JsonElement writeClassloader(final ConfiguredPluginClassLoader innerGroup) {
        return new JsonPrimitive(innerGroup.toString());
    }
    
    static {
        FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
    }
}
