// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.entity.EntityType;
import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PreSpawnerSpawnEvent extends PreCreatureSpawnEvent
{
    private final Location spawnerLocation;
    
    @ApiStatus.Internal
    public PreSpawnerSpawnEvent(final Location location, final EntityType type, final Location spawnerLocation) {
        super(location, type, CreatureSpawnEvent.SpawnReason.SPAWNER);
        this.spawnerLocation = spawnerLocation;
    }
    
    public Location getSpawnerLocation() {
        return this.spawnerLocation.clone();
    }
}
