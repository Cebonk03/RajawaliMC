// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.entity.EntityType;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

@NullMarked
public class PreCreatureSpawnEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Location location;
    private final EntityType type;
    private final CreatureSpawnEvent.SpawnReason reason;
    private boolean shouldAbortSpawn;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PreCreatureSpawnEvent(final Location location, final EntityType type, final CreatureSpawnEvent.SpawnReason reason) {
        this.location = location;
        this.type = type;
        this.reason = reason;
    }
    
    public Location getSpawnLocation() {
        return this.location.clone();
    }
    
    public EntityType getType() {
        return this.type;
    }
    
    public CreatureSpawnEvent.SpawnReason getReason() {
        return this.reason;
    }
    
    public boolean shouldAbortSpawn() {
        return this.shouldAbortSpawn;
    }
    
    public void setShouldAbortSpawn(final boolean shouldAbortSpawn) {
        this.shouldAbortSpawn = shouldAbortSpawn;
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
        return PreCreatureSpawnEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PreCreatureSpawnEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
