// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.Explosive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class ExplosionPrimeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private float radius;
    private boolean fire;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ExplosionPrimeEvent(@NotNull final Entity entity, final float radius, final boolean fire) {
        super(entity);
        this.radius = radius;
        this.fire = fire;
    }
    
    @ApiStatus.Internal
    public ExplosionPrimeEvent(@NotNull final Explosive explosive) {
        this(explosive, explosive.getYield(), explosive.isIncendiary());
    }
    
    public float getRadius() {
        return this.radius;
    }
    
    public void setRadius(final float radius) {
        this.radius = radius;
    }
    
    public boolean getFire() {
        return this.fire;
    }
    
    public void setFire(final boolean fire) {
        this.fire = fire;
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
    @Override
    public HandlerList getHandlers() {
        return ExplosionPrimeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ExplosionPrimeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
