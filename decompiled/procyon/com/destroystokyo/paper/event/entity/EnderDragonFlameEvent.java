// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EnderDragonFlameEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final AreaEffectCloud areaEffectCloud;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EnderDragonFlameEvent(final EnderDragon enderDragon, final AreaEffectCloud areaEffectCloud) {
        super(enderDragon);
        this.areaEffectCloud = areaEffectCloud;
    }
    
    @Override
    public EnderDragon getEntity() {
        return (EnderDragon)super.getEntity();
    }
    
    public AreaEffectCloud getAreaEffectCloud() {
        return this.areaEffectCloud;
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
        return EnderDragonFlameEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EnderDragonFlameEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
