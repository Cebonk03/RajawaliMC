// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Bukkit;
import com.destroystokyo.paper.exception.ServerException;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class ServerExceptionEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final ServerException exception;
    
    @ApiStatus.Internal
    public ServerExceptionEvent(final ServerException exception) {
        super(!Bukkit.isPrimaryThread());
        this.exception = exception;
    }
    
    public ServerException getException() {
        return this.exception;
    }
    
    @Override
    public HandlerList getHandlers() {
        return ServerExceptionEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ServerExceptionEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
