/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PreSpawnerSpawnEvent
extends PreCreatureSpawnEvent {
    private final Location spawnerLocation;
    private static transient /* synthetic */ String uYIubJiofh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PreSpawnerSpawnEvent(Location location, EntityType type, Location spawnerLocation) {
        super(location, type, CreatureSpawnEvent.SpawnReason.SPAWNER);
        this.spawnerLocation = spawnerLocation;
    }

    public Location getSpawnerLocation() {
        return this.spawnerLocation.clone();
    }
}

