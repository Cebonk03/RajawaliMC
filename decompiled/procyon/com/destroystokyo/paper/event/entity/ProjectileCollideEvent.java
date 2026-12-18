// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@Deprecated(since = "1.19.3")
public class ProjectileCollideEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    @NotNull
    private final Entity collidedWith;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ProjectileCollideEvent(@NotNull final Projectile projectile, @NotNull final Entity collidedWith) {
        super(projectile);
        this.collidedWith = collidedWith;
    }
    
    @NotNull
    @Override
    public Projectile getEntity() {
        return (Projectile)super.getEntity();
    }
    
    @NotNull
    public Entity getCollidedWith() {
        return this.collidedWith;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ProjectileCollideEvent.HANDLER_LIST;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ProjectileCollideEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
