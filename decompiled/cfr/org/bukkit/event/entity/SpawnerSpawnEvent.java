/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpawnerSpawnEvent
extends EntitySpawnEvent {
    private final CreatureSpawner spawner;
    private static transient /* synthetic */ String sNClqgAOKG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public SpawnerSpawnEvent(@NotNull Entity spawnee, @Nullable CreatureSpawner spawner) {
        super(spawnee);
        this.spawner = spawner;
    }

    @Nullable
    public CreatureSpawner getSpawner() {
        return this.spawner;
    }
}

