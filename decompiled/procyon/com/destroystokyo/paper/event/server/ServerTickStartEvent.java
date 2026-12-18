// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class ServerTickStartEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final int tickNumber;
    
    @ApiStatus.Internal
    public ServerTickStartEvent(final int tickNumber) {
        this.tickNumber = tickNumber;
    }
    
    public int getTickNumber() {
        return this.tickNumber;
    }
    
    @Override
    public HandlerList getHandlers() {
        return ServerTickStartEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ServerTickStartEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
