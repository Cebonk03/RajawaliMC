// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.server.ServerEvent;

@NullMarked
public class ServerResourcesReloadedEvent extends ServerEvent
{
    public static final HandlerList HANDLER_LIST;
    private final Cause cause;
    
    @ApiStatus.Internal
    public ServerResourcesReloadedEvent(final Cause cause) {
        this.cause = cause;
    }
    
    public Cause getCause() {
        return this.cause;
    }
    
    public static HandlerList getHandlerList() {
        return ServerResourcesReloadedEvent.HANDLER_LIST;
    }
    
    @Override
    public HandlerList getHandlers() {
        return ServerResourcesReloadedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        COMMAND, 
        PLUGIN;
    }
}
