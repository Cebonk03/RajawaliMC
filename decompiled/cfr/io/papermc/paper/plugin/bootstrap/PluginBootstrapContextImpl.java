/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.bootstrap;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEventManager;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.nio.file.Path;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jetbrains.annotations.NotNull;

public final class PluginBootstrapContextImpl
implements BootstrapContext {
    private final PluginMeta config;
    private final Path dataFolder;
    private final ComponentLogger logger;
    private final Path pluginSource;
    private boolean allowsLifecycleRegistration = true;
    private final PaperLifecycleEventManager<BootstrapContext> lifecycleEventManager = new PaperLifecycleEventManager<PluginBootstrapContextImpl>(this, () -> this.allowsLifecycleRegistration);
    private static transient /* synthetic */ String DyukiQobgm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PluginBootstrapContextImpl(PluginMeta config, Path dataFolder, ComponentLogger logger, Path pluginSource) {
        this.config = config;
        this.dataFolder = dataFolder;
        this.logger = logger;
        this.pluginSource = pluginSource;
    }

    public static PluginBootstrapContextImpl create(PluginProvider<?> provider, Path pluginFolder) {
        Path dataFolder = pluginFolder.resolve(provider.getMeta().getName());
        return new PluginBootstrapContextImpl(provider.getMeta(), dataFolder, provider.getLogger(), provider.getSource());
    }

    @Override
    @NotNull
    public PluginMeta getConfiguration() {
        return this.config;
    }

    @Override
    @NotNull
    public Path getDataDirectory() {
        return this.dataFolder;
    }

    @Override
    @NotNull
    public ComponentLogger getLogger() {
        return this.logger;
    }

    @Override
    @NotNull
    public Path getPluginSource() {
        return this.pluginSource;
    }

    @Override
    @NotNull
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

