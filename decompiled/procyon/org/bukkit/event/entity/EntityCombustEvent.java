// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityCombustEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private float duration;
    private boolean cancelled;
    
    @Deprecated(since = "1.21", forRemoval = true)
    @ApiStatus.Internal
    public EntityCombustEvent(@NotNull final Entity combustee, final int duration) {
        this(combustee, (float)duration);
    }
    
    @ApiStatus.Internal
    public EntityCombustEvent(@NotNull final Entity combustee, final float duration) {
        super(combustee);
        this.duration = duration;
    }
    
    public float getDuration() {
        return this.duration;
    }
    
    public void setDuration(final float duration) {
        this.duration = duration;
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public void setDuration(final int duration) {
        this.duration = (float)duration;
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
        return EntityCombustEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityCombustEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
