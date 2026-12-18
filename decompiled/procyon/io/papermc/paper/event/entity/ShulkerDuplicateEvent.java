// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Shulker;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class ShulkerDuplicateEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Shulker parent;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ShulkerDuplicateEvent(final Shulker child, final Shulker parent) {
        super(child);
        this.parent = parent;
    }
    
    @Override
    public Shulker getEntity() {
        return (Shulker)super.getEntity();
    }
    
    public Shulker getParent() {
        return this.parent;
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
        return ShulkerDuplicateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ShulkerDuplicateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
