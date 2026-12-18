// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.SkeletonHorse;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class SkeletonHorseTrapEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final List<HumanEntity> eligibleHumans;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public SkeletonHorseTrapEvent(final SkeletonHorse horse, final List<HumanEntity> eligibleHumans) {
        super(horse);
        this.eligibleHumans = eligibleHumans;
    }
    
    @Override
    public SkeletonHorse getEntity() {
        return (SkeletonHorse)super.getEntity();
    }
    
    public List<HumanEntity> getEligibleHumans() {
        return this.eligibleHumans;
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
        return SkeletonHorseTrapEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return SkeletonHorseTrapEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
