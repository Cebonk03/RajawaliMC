// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.World;
import org.bukkit.PortalType;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityPortalReadyEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final PortalType portalType;
    private World targetWorld;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityPortalReadyEvent(final Entity entity, final World targetWorld, final PortalType portalType) {
        super(entity);
        this.targetWorld = targetWorld;
        this.portalType = portalType;
    }
    
    public World getTargetWorld() {
        return this.targetWorld;
    }
    
    public void setTargetWorld(final World targetWorld) {
        this.targetWorld = targetWorld;
    }
    
    public PortalType getPortalType() {
        return this.portalType;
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
        return EntityPortalReadyEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityPortalReadyEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
