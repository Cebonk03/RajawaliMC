// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import org.apache.logging.log4j.LogManager;
import org.slf4j.LoggerFactory;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import java.util.logging.Logger;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.Server;
import org.jetbrains.annotations.Nullable;
import java.io.InputStream;
import org.bukkit.configuration.file.FileConfiguration;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.nio.file.Path;
import org.jetbrains.annotations.NotNull;
import java.io.File;
import net.kyori.adventure.key.Namespaced;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import org.bukkit.command.TabExecutor;

public interface Plugin extends TabExecutor, LifecycleEventOwner, Namespaced
{
    @NotNull
    File getDataFolder();
    
    @NotNull
    default Path getDataPath() {
        return this.getDataFolder().toPath();
    }
    
    @Deprecated
    @NotNull
    PluginDescriptionFile getDescription();
    
    @NotNull
    PluginMeta getPluginMeta();
    
    @NotNull
    FileConfiguration getConfig();
    
    @Nullable
    InputStream getResource(@NotNull final String p0);
    
    void saveConfig();
    
    void saveDefaultConfig();
    
    void saveResource(@NotNull final String p0, final boolean p1);
    
    void reloadConfig();
    
    @Deprecated(forRemoval = true)
    @NotNull
    PluginLoader getPluginLoader();
    
    @NotNull
    Server getServer();
    
    boolean isEnabled();
    
    void onDisable();
    
    void onLoad();
    
    void onEnable();
    
    boolean isNaggable();
    
    void setNaggable(final boolean p0);
    
    @Nullable
    ChunkGenerator getDefaultWorldGenerator(@NotNull final String p0, @Nullable final String p1);
    
    @Nullable
    BiomeProvider getDefaultBiomeProvider(@NotNull final String p0, @Nullable final String p1);
    
    @NotNull
    Logger getLogger();
    
    @NotNull
    default ComponentLogger getComponentLogger() {
        return ComponentLogger.logger(this.getLogger().getName());
    }
    
    @NotNull
    default org.slf4j.Logger getSLF4JLogger() {
        return LoggerFactory.getLogger(this.getLogger().getName());
    }
    
    @Deprecated
    @NotNull
    default org.apache.logging.log4j.Logger getLog4JLogger() {
        return LogManager.getLogger(this.getLogger().getName());
    }
    
    @NotNull
    String getName();
    
    LifecycleEventManager<Plugin> getLifecycleManager();
}
