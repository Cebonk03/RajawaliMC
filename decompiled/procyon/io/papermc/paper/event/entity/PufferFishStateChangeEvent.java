// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.PufferFish;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class PufferFishStateChangeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final int newPuffState;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PufferFishStateChangeEvent(final PufferFish entity, final int newPuffState) {
        super(entity);
        this.newPuffState = newPuffState;
    }
    
    @Override
    public PufferFish getEntity() {
        return (PufferFish)super.getEntity();
    }
    
    public int getNewPuffState() {
        return this.newPuffState;
    }
    
    public boolean isInflating() {
        return this.newPuffState > this.getEntity().getPuffState();
    }
    
    public boolean isDeflating() {
        return this.newPuffState < this.getEntity().getPuffState();
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PufferFishStateChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PufferFishStateChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
