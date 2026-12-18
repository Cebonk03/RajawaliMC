// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.PortalType;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityPortalEnterEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Location location;
    private final PortalType portalType;
    private boolean cancelled;
    
    @Deprecated(since = "1.21")
    @ApiStatus.Internal
    public EntityPortalEnterEvent(@NotNull final Entity entity, @NotNull final Location location) {
        this(entity, location, PortalType.CUSTOM);
    }
    
    @ApiStatus.Internal
    public EntityPortalEnterEvent(@NotNull final Entity entity, @NotNull final Location location, @NotNull final PortalType portalType) {
        super(entity);
        this.location = location;
        this.portalType = portalType;
    }
    
    @NotNull
    public Location getLocation() {
        return this.location.clone();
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
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityPortalEnterEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityPortalEnterEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
