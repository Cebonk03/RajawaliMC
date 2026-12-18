// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

public class EntityRemoveEvent extends EntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Cause cause;
    
    @ApiStatus.Internal
    public EntityRemoveEvent(@NotNull final Entity entity, @NotNull final Cause cause) {
        super(entity);
        this.cause = cause;
    }
    
    @NotNull
    public Cause getCause() {
        return this.cause;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityRemoveEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityRemoveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        DEATH, 
        DESPAWN, 
        DROP, 
        ENTER_BLOCK, 
        EXPLODE, 
        HIT, 
        MERGE, 
        OUT_OF_WORLD, 
        PICKUP, 
        PLAYER_QUIT, 
        PLUGIN, 
        TRANSFORMATION, 
        UNLOAD, 
        DISCARD;
    }
}
