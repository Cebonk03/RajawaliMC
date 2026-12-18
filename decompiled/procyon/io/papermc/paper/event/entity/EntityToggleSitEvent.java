// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityToggleSitEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean isSitting;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityToggleSitEvent(final Entity entity, final boolean isSitting) {
        super(entity);
        this.isSitting = isSitting;
    }
    
    public boolean getSittingState() {
        return this.isSitting;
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
        return EntityToggleSitEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityToggleSitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
