// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.storage.ProviderStorage;
import net.minecraft.server.dedicated.DedicatedServer;
import java.util.Set;
import io.papermc.paper.plugin.provider.type.paper.PaperPluginParent;
import io.papermc.paper.plugin.provider.type.spigot.SpigotPluginProvider;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import java.util.TreeSet;
import io.papermc.paper.plugin.provider.source.PluginFlagProviderSource;
import io.papermc.paper.plugin.provider.source.ProviderSource;
import io.papermc.paper.plugin.util.EntrypointUtil;
import io.papermc.paper.plugin.provider.source.DirectoryProviderSource;
import org.jetbrains.annotations.Nullable;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import io.papermc.paper.configuration.PaperConfigurations;
import java.io.File;
import org.jetbrains.annotations.NotNull;
import joptsimple.OptionSet;
import java.util.List;
import org.bukkit.plugin.java.LibraryLoader;
import java.util.Objects;
import java.util.function.Function;
import io.papermc.paper.pluginremap.PluginRemapper;
import java.nio.file.Path;
import org.slf4j.Logger;

public class PluginInitializerManager
{
    private static final Logger LOGGER;
    private static PluginInitializerManager impl;
    private final Path pluginDirectory;
    private final Path updateDirectory;
    public final PluginRemapper pluginRemapper;
    
    PluginInitializerManager(final Path pluginDirectory, final Path updateDirectory) {
        this.pluginDirectory = pluginDirectory;
        this.updateDirectory = updateDirectory;
        this.pluginRemapper = (Boolean.getBoolean("paper.disablePluginRemapping") ? null : PluginRemapper.create(pluginDirectory));
        Function<List<Path>, List<Path>> identity;
        if (this.pluginRemapper == null) {
            identity = Function.identity();
        }
        else {
            final PluginRemapper pluginRemapper = this.pluginRemapper;
            Objects.requireNonNull(pluginRemapper);
            identity = (Function<List<Path>, List<Path>>)pluginRemapper::remapLibraries;
        }
        LibraryLoader.REMAPPER = identity;
    }
    
    private static PluginInitializerManager parse(@NotNull final OptionSet minecraftOptionSet) throws Exception {
        final File configFileLocationBukkit = (File)minecraftOptionSet.valueOf("bukkit-settings");
        final Path pluginDirectory = ((File)minecraftOptionSet.valueOf("plugins")).toPath();
        final YamlConfiguration configuration = PaperConfigurations.loadLegacyConfigFile(configFileLocationBukkit);
        final String updateDirectoryName = configuration.getString("settings.update-folder", "update");
        if (updateDirectoryName.isBlank()) {
            return new PluginInitializerManager(pluginDirectory, null);
        }
        final Path resolvedUpdateDirectory = pluginDirectory.resolve(updateDirectoryName);
        if (!Files.isDirectory(resolvedUpdateDirectory, new LinkOption[0])) {
            if (Files.exists(resolvedUpdateDirectory, new LinkOption[0])) {
                PluginInitializerManager.LOGGER.error("Misconfigured update directory!");
                PluginInitializerManager.LOGGER.error("Your configured update directory ({}) in bukkit.yml is pointing to a non-directory path. Auto updating functionality will not work.", resolvedUpdateDirectory);
            }
            return new PluginInitializerManager(pluginDirectory, null);
        }
        boolean isSameFile;
        try {
            isSameFile = Files.isSameFile(resolvedUpdateDirectory, pluginDirectory);
        }
        catch (final IOException e) {
            PluginInitializerManager.LOGGER.error("Misconfigured update directory!");
            PluginInitializerManager.LOGGER.error("Failed to compare update/plugin directory", e);
            return new PluginInitializerManager(pluginDirectory, null);
        }
        if (isSameFile) {
            PluginInitializerManager.LOGGER.error("Misconfigured update directory!");
            PluginInitializerManager.LOGGER.error("Your configured update directory (%s) in bukkit.yml is pointing to the same location as the plugin directory (%s). Disabling auto updating functionality.".formatted(resolvedUpdateDirectory, pluginDirectory));
            return new PluginInitializerManager(pluginDirectory, null);
        }
        return new PluginInitializerManager(pluginDirectory, resolvedUpdateDirectory);
    }
    
    public static PluginInitializerManager init(final OptionSet optionSet) throws Exception {
        return PluginInitializerManager.impl = parse(optionSet);
    }
    
    public static PluginInitializerManager instance() {
        return PluginInitializerManager.impl;
    }
    
    @NotNull
    public Path pluginDirectoryPath() {
        return this.pluginDirectory;
    }
    
    @Nullable
    public Path pluginUpdatePath() {
        return this.updateDirectory;
    }
    
    public static void load(final OptionSet optionSet) throws Exception {
        PluginInitializerManager.LOGGER.info("Initializing plugins...");
        final PluginInitializerManager pluginSystem = init(optionSet);
        if (pluginSystem.pluginRemapper != null) {
            pluginSystem.pluginRemapper.loadingPlugins();
        }
        EntrypointUtil.registerProvidersFromSource((ProviderSource<Path, Object>)DirectoryProviderSource.INSTANCE, pluginSystem.pluginDirectoryPath());
        final List<Path> files = optionSet.valuesOf("add-plugin").stream().map((Function<? super Object, ? extends Path>)File::toPath).toList();
        EntrypointUtil.registerProvidersFromSource((ProviderSource<List<Path>, Object>)PluginFlagProviderSource.INSTANCE, files);
        final List<Path> dirs = optionSet.valuesOf("add-plugin-dir").stream().map((Function<? super Object, ? extends Path>)File::toPath).toList();
        dirs.forEach(pluginDir -> EntrypointUtil.registerProvidersFromSource((ProviderSource<Path, Object>)DirectoryProviderSource.INSTANCE_NO_CREATE, pluginDir));
        final Set<String> paperPluginNames = new TreeSet<String>();
        final Set<String> legacyPluginNames = new TreeSet<String>();
        LaunchEntryPointHandler.INSTANCE.getStorage().forEach((entrypoint, providerStorage) -> providerStorage.getRegisteredProviders().forEach(provider -> {
            if (provider instanceof final SpigotPluginProvider legacy) {
                legacyPluginNames.add(String.format("%s (%s)", legacy.getMeta().getName(), legacy.getMeta().getVersion()));
            }
            else if (provider instanceof final PaperPluginParent.PaperServerPluginProvider paper) {
                paperPluginNames.add(String.format("%s (%s)", provider.getMeta().getName(), provider.getMeta().getVersion()));
            }
        }));
        final int total = paperPluginNames.size() + legacyPluginNames.size();
        PluginInitializerManager.LOGGER.info("Initialized {} plugin{}", (Object)total, (total == 1) ? "" : "s");
        if (!paperPluginNames.isEmpty()) {
            if (PluginInitializerManager.LOGGER.isDebugEnabled()) {
                PluginInitializerManager.LOGGER.info("Paper plugins ({}):\n - {}", (Object)paperPluginNames.size(), String.join("\n - ", paperPluginNames));
            }
            else {
                PluginInitializerManager.LOGGER.info("Paper plugins ({}):\n - {}", (Object)paperPluginNames.size(), String.join(", ", paperPluginNames));
            }
        }
        if (!legacyPluginNames.isEmpty()) {
            if (PluginInitializerManager.LOGGER.isDebugEnabled()) {
                PluginInitializerManager.LOGGER.info("Bukkit plugins ({}):\n - {}", (Object)legacyPluginNames.size(), String.join("\n - ", legacyPluginNames));
            }
            else {
                PluginInitializerManager.LOGGER.info("Bukkit plugins ({}):\n - {}", (Object)legacyPluginNames.size(), String.join(", ", legacyPluginNames));
            }
        }
    }
    
    public static void reload(final DedicatedServer dedicatedServer) {
        LaunchEntryPointHandler.INSTANCE.populateProviderStorage();
        try {
            load(dedicatedServer.options);
        }
        catch (final Exception e) {
            throw new RuntimeException("Failed to reload!", e);
        }
        boolean hasPaperPlugin = false;
        for (final PluginProvider<?> provider : LaunchEntryPointHandler.INSTANCE.getStorage().get(Entrypoint.PLUGIN).getRegisteredProviders()) {
            if (provider instanceof PaperPluginParent.PaperServerPluginProvider) {
                hasPaperPlugin = true;
                break;
            }
        }
        if (hasPaperPlugin) {
            PluginInitializerManager.LOGGER.warn("======== WARNING ========");
            PluginInitializerManager.LOGGER.warn("You are reloading while having Paper plugins installed on your server.");
            PluginInitializerManager.LOGGER.warn("Paper plugins do NOT support being reloaded. This will cause some unexpected issues.");
            PluginInitializerManager.LOGGER.warn("=========================");
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
