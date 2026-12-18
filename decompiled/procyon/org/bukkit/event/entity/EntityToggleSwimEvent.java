// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityToggleSwimEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean isSwimming;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityToggleSwimEvent(@NotNull final LivingEntity livingEntity, final boolean isSwimming) {
        super(livingEntity);
        this.isSwimming = isSwimming;
    }
    
    public boolean isSwimming() {
        return this.isSwimming;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Deprecated
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityToggleSwimEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityToggleSwimEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
