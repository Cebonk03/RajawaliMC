// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityPathfindEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity targetEntity;
    private final Location location;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityPathfindEvent(final Entity entity, final Location location, final Entity targetEntity) {
        super(entity);
        this.targetEntity = targetEntity;
        this.location = location;
    }
    
    @Override
    public Entity getEntity() {
        return this.entity;
    }
    
    public Entity getTargetEntity() {
        return this.targetEntity;
    }
    
    public Location getLoc() {
        return this.location.clone();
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
        return EntityPathfindEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityPathfindEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
