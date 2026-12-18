/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin;

import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import net.kyori.adventure.key.Namespaced;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.apache.logging.log4j.LogManager;
import org.bukkit.Server;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginLoader;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface Plugin
extends TabExecutor,
LifecycleEventOwner,
Namespaced {
    @NotNull
    public File getDataFolder();

    @NotNull
    default public Path getDataPath() {
        return this.getDataFolder().toPath();
    }

    @Deprecated
    @NotNull
    public PluginDescriptionFile getDescription();

    @Override
    @NotNull
    public PluginMeta getPluginMeta();

    @NotNull
    public FileConfiguration getConfig();

    @Nullable
    public InputStream getResource(@NotNull String var1);

    public void saveConfig();

    public void saveDefaultConfig();

    public void saveResource(@NotNull String var1, boolean var2);

    public void reloadConfig();

    @Deprecated(forRemoval=true)
    @NotNull
    public PluginLoader getPluginLoader();

    @NotNull
    public Server getServer();

    public boolean isEnabled();

    public void onDisable();

    public void onLoad();

    public void onEnable();

    public boolean isNaggable();

    public void setNaggable(boolean var1);

    @Nullable
    public ChunkGenerator getDefaultWorldGenerator(@NotNull String var1, @Nullable String var2);

    @Nullable
    public BiomeProvider getDefaultBiomeProvider(@NotNull String var1, @Nullable String var2);

    @NotNull
    public java.util.logging.Logger getLogger();

    @NotNull
    default public ComponentLogger getComponentLogger() {
        return ComponentLogger.logger(this.getLogger().getName());
    }

    @NotNull
    default public Logger getSLF4JLogger() {
        return LoggerFactory.getLogger(this.getLogger().getName());
    }

    @Deprecated
    @NotNull
    default public org.apache.logging.log4j.Logger getLog4JLogger() {
        return LogManager.getLogger(this.getLogger().getName());
    }

    @NotNull
    public String getName();

    public @NotNull LifecycleEventManager<Plugin> getLifecycleManager();
}

