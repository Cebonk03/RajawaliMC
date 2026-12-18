// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Enderman;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EndermanEscapeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Reason reason;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EndermanEscapeEvent(final Enderman entity, final Reason reason) {
        super(entity);
        this.reason = reason;
    }
    
    @Override
    public Enderman getEntity() {
        return (Enderman)super.getEntity();
    }
    
    public Reason getReason() {
        return this.reason;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return EndermanEscapeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EndermanEscapeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Reason
    {
        RUNAWAY, 
        INDIRECT, 
        CRITICAL_HIT, 
        STARE, 
        DROWN;
    }
}
