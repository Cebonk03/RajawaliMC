// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import java.util.logging.Logger;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.generator.BiomeProvider;
import org.jetbrains.annotations.Nullable;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.Server;
import org.bukkit.plugin.PluginLoader;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;
import java.util.logging.LogRecord;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginLogger;
import java.io.InputStream;
import org.bukkit.configuration.file.FileConfiguration;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.io.File;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginBase;

public class MinecraftInternalPlugin extends PluginBase
{
    private boolean enabled;
    private final String pluginName;
    private PluginDescriptionFile pdf;
    
    public MinecraftInternalPlugin() {
        this.enabled = true;
        this.pluginName = "Minecraft";
        this.pdf = new PluginDescriptionFile(this.pluginName, "1.0", "nms");
    }
    
    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public File getDataFolder() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public PluginDescriptionFile getDescription() {
        return this.pdf;
    }
    
    @Override
    public PluginMeta getPluginMeta() {
        return this.pdf;
    }
    
    @Override
    public FileConfiguration getConfig() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public InputStream getResource(final String filename) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void saveConfig() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void saveDefaultConfig() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void saveResource(final String resourcePath, final boolean replace) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void reloadConfig() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @NotNull
    @Override
    public PluginLogger getLogger() {
        return new PluginLogger(this, new MinecraftInternalPlugin()) {
            @Override
            public void log(@NotNull final LogRecord logRecord) {
                MinecraftServer.LOGGER.info(logRecord.getMessage());
            }
        };
    }
    
    @Override
    public PluginLoader getPluginLoader() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @NotNull
    @Override
    public Server getServer() {
        return MinecraftServer.getServer().server;
    }
    
    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
    
    @Override
    public void onDisable() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void onLoad() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void onEnable() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public boolean isNaggable() {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public void setNaggable(final boolean canNag) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public ChunkGenerator getDefaultWorldGenerator(final String worldName, final String id) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Nullable
    @Override
    public BiomeProvider getDefaultBiomeProvider(@NotNull final String worldName, @Nullable final String id) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String alias, final String[] args) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @NotNull
    @Override
    public LifecycleEventManager<Plugin> getLifecycleManager() {
        throw new UnsupportedOperationException("Not supported.");
    }
}
