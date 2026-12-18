// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.HandlerList;

public class PluginDisableEvent extends PluginEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public PluginDisableEvent(@NotNull final Plugin plugin) {
        super(plugin);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PluginDisableEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PluginDisableEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
