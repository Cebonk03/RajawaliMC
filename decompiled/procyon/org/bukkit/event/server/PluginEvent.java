// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public abstract class PluginEvent extends ServerEvent
{
    private final Plugin plugin;
    
    protected PluginEvent(@NotNull final Plugin plugin) {
        this.plugin = plugin;
    }
    
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }
}
