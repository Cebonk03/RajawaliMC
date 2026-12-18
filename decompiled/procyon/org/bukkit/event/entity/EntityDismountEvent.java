// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityDismountEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity dismounted;
    private final boolean isCancellable;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityDismountEvent(@NotNull final Entity entity, @NotNull final Entity dismounted) {
        this(entity, dismounted, true);
    }
    
    @ApiStatus.Internal
    public EntityDismountEvent(@NotNull final Entity entity, @NotNull final Entity dismounted, final boolean isCancellable) {
        super(entity);
        this.dismounted = dismounted;
        this.isCancellable = isCancellable;
    }
    
    @NotNull
    public Entity getDismounted() {
        return this.dismounted;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        if (cancel && !this.isCancellable) {
            return;
        }
        this.cancelled = cancel;
    }
    
    public boolean isCancellable() {
        return this.isCancellable;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityDismountEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityDismountEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
