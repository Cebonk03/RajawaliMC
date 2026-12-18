// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityUnleashEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final UnleashReason reason;
    private boolean dropLeash;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public EntityUnleashEvent(@NotNull final Entity entity, @NotNull final UnleashReason reason) {
        this(entity, reason, false);
    }
    
    @ApiStatus.Internal
    public EntityUnleashEvent(@NotNull final Entity entity, @NotNull final UnleashReason reason, final boolean dropLeash) {
        super(entity);
        this.reason = reason;
        this.dropLeash = dropLeash;
    }
    
    @NotNull
    public UnleashReason getReason() {
        return this.reason;
    }
    
    public boolean isDropLeash() {
        return this.dropLeash;
    }
    
    public void setDropLeash(final boolean dropLeash) {
        this.dropLeash = dropLeash;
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
        return EntityUnleashEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityUnleashEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum UnleashReason
    {
        HOLDER_GONE, 
        PLAYER_UNLEASH, 
        DISTANCE, 
        UNKNOWN;
    }
}
