// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class ServerTickEndEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final int tickNumber;
    private final double tickDuration;
    private final long timeEnd;
    
    @ApiStatus.Internal
    public ServerTickEndEvent(final int tickNumber, final double tickDuration, final long timeRemaining) {
        this.tickNumber = tickNumber;
        this.tickDuration = tickDuration;
        this.timeEnd = System.nanoTime() + timeRemaining;
    }
    
    public int getTickNumber() {
        return this.tickNumber;
    }
    
    public double getTickDuration() {
        return this.tickDuration;
    }
    
    public long getTimeRemaining() {
        return this.timeEnd - System.nanoTime();
    }
    
    @Override
    public HandlerList getHandlers() {
        return ServerTickEndEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ServerTickEndEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
