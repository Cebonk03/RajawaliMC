// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.bukkit.event.HandlerList;

public class EntityPortalExitEvent extends EntityTeleportEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Vector before;
    private Vector after;
    
    @ApiStatus.Internal
    public EntityPortalExitEvent(@NotNull final Entity entity, @NotNull final Location from, @NotNull final Location to, @NotNull final Vector before, @NotNull final Vector after) {
        super(entity, from, to);
        this.before = before;
        this.after = after;
    }
    
    @NotNull
    public Vector getBefore() {
        return this.before.clone();
    }
    
    @NotNull
    public Vector getAfter() {
        return this.after.clone();
    }
    
    public void setAfter(@NotNull final Vector after) {
        this.after = after.clone();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityPortalExitEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityPortalExitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
