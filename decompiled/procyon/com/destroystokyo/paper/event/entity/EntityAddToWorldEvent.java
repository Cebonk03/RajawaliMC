// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityAddToWorldEvent extends EntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final World world;
    
    @ApiStatus.Internal
    public EntityAddToWorldEvent(final Entity entity, final World world) {
        super(entity);
        this.world = world;
    }
    
    public World getWorld() {
        return this.world;
    }
    
    @Override
    public HandlerList getHandlers() {
        return EntityAddToWorldEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityAddToWorldEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
