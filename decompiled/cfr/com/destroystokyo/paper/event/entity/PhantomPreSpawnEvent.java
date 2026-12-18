/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PhantomPreSpawnEvent
extends PreCreatureSpawnEvent {
    private final Entity entity;
    private static transient /* synthetic */ String bUzOYVwugn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PhantomPreSpawnEvent(Location location, Entity entity, CreatureSpawnEvent.SpawnReason reason) {
        super(location, EntityType.PHANTOM, reason);
        this.entity = entity;
    }

    public Entity getSpawningEntity() {
        return this.entity;
    }
}

