// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import java.util.Collections;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityTransformEvent;

@NullMarked
public class EntityZapEvent extends EntityTransformEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final LightningStrike bolt;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityZapEvent(final Entity entity, final LightningStrike bolt, final Entity replacementEntity) {
        super(entity, Collections.singletonList(replacementEntity), TransformReason.LIGHTNING);
        this.bolt = bolt;
    }
    
    public LightningStrike getBolt() {
        return this.bolt;
    }
    
    public Entity getReplacementEntity() {
        return super.getTransformedEntity();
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
        return EntityZapEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityZapEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
