/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.bootstrap;

import io.papermc.paper.plugin.PluginInitializerManager;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.nio.file.Path;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jetbrains.annotations.NotNull;

public final class PluginProviderContextImpl
implements PluginProviderContext {
    private final PluginMeta config;
    private final Path dataFolder;
    private final ComponentLogger logger;
    private final Path pluginSource;
    private static transient /* synthetic */ String QJcPeYSYwL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PluginProviderContextImpl(PluginMeta config, Path dataFolder, ComponentLogger logger, Path pluginSource) {
        this.config = config;
        this.dataFolder = dataFolder;
        this.logger = logger;
        this.pluginSource = pluginSource;
    }

    public static PluginProviderContextImpl create(PluginMeta config, ComponentLogger logger, Path pluginSource) {
        Path dataFolder = PluginInitializerManager.instance().pluginDirectoryPath().resolve(config.getName());
        return new PluginProviderContextImpl(config, dataFolder, logger, pluginSource);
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
}

