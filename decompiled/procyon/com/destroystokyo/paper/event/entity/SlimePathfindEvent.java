// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Slime;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class SlimePathfindEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public SlimePathfindEvent(final Slime slime) {
        super(slime);
    }
    
    @Override
    public Slime getEntity() {
        return (Slime)super.getEntity();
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
        return SlimePathfindEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return SlimePathfindEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
