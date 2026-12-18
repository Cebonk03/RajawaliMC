// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.bootstrap;

import org.jetbrains.annotations.NotNull;
import io.papermc.paper.plugin.PluginInitializerManager;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import java.nio.file.Path;
import io.papermc.paper.plugin.configuration.PluginMeta;

public final class PluginProviderContextImpl implements PluginProviderContext
{
    private final PluginMeta config;
    private final Path dataFolder;
    private final ComponentLogger logger;
    private final Path pluginSource;
    
    public PluginProviderContextImpl(final PluginMeta config, final Path dataFolder, final ComponentLogger logger, final Path pluginSource) {
        this.config = config;
        this.dataFolder = dataFolder;
        this.logger = logger;
        this.pluginSource = pluginSource;
    }
    
    public static PluginProviderContextImpl create(final PluginMeta config, final ComponentLogger logger, final Path pluginSource) {
        final Path dataFolder = PluginInitializerManager.instance().pluginDirectoryPath().resolve(config.getName());
        return new PluginProviderContextImpl(config, dataFolder, logger, pluginSource);
    }
    
    @NotNull
    @Override
    public PluginMeta getConfiguration() {
        return this.config;
    }
    
    @NotNull
    @Override
    public Path getDataDirectory() {
        return this.dataFolder;
    }
    
    @NotNull
    @Override
    public ComponentLogger getLogger() {
        return this.logger;
    }
    
    @NotNull
    @Override
    public Path getPluginSource() {
        return this.pluginSource;
    }
}
