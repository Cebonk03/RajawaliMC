// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.bootstrap;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEventManager;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import java.nio.file.Path;
import io.papermc.paper.plugin.configuration.PluginMeta;

public final class PluginBootstrapContextImpl implements BootstrapContext
{
    private final PluginMeta config;
    private final Path dataFolder;
    private final ComponentLogger logger;
    private final Path pluginSource;
    private boolean allowsLifecycleRegistration;
    private final PaperLifecycleEventManager<BootstrapContext> lifecycleEventManager;
    
    public PluginBootstrapContextImpl(final PluginMeta config, final Path dataFolder, final ComponentLogger logger, final Path pluginSource) {
        this.allowsLifecycleRegistration = true;
        this.lifecycleEventManager = new PaperLifecycleEventManager<BootstrapContext>(this, () -> this.allowsLifecycleRegistration);
        this.config = config;
        this.dataFolder = dataFolder;
        this.logger = logger;
        this.pluginSource = pluginSource;
    }
    
    public static PluginBootstrapContextImpl create(final PluginProvider<?> provider, final Path pluginFolder) {
        final Path dataFolder = pluginFolder.resolve(provider.getMeta().getName());
        return new PluginBootstrapContextImpl(provider.getMeta(), dataFolder, provider.getLogger(), provider.getSource());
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
    
    @NotNull
    @Override
    public PluginMeta getPluginMeta() {
        return this.config;
    }
    
    @Override
    public LifecycleEventManager<BootstrapContext> getLifecycleManager() {
        return this.lifecycleEventManager;
    }
    
    public void lockLifecycleEventRegistration() {
        this.allowsLifecycleRegistration = false;
    }
}
