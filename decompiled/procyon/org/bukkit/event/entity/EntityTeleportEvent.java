// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityTeleportEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Location from;
    private Location to;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityTeleportEvent(@NotNull final Entity entity, @NotNull final Location from, @Nullable final Location to) {
        super(entity);
        this.from = from;
        this.to = to;
    }
    
    @NotNull
    public Location getFrom() {
        return this.from;
    }
    
    public void setFrom(@NotNull final Location from) {
        this.from = from.clone();
    }
    
    @Nullable
    public Location getTo() {
        return this.to;
    }
    
    public void setTo(@Nullable final Location to) {
        this.to = ((to != null) ? to.clone() : null);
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
        return EntityTeleportEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityTeleportEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
