// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.event.HandlerList;

public class ServerLoadEvent extends ServerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final LoadType type;
    
    @ApiStatus.Internal
    public ServerLoadEvent(@NotNull final LoadType type) {
        this.type = type;
    }
    
    @NotNull
    public LoadType getType() {
        return this.type;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ServerLoadEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ServerLoadEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum LoadType
    {
        STARTUP, 
        RELOAD;
    }
}
