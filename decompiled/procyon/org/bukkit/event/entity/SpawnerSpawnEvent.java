// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.block.CreatureSpawner;

public class SpawnerSpawnEvent extends EntitySpawnEvent
{
    private final CreatureSpawner spawner;
    
    @ApiStatus.Internal
    public SpawnerSpawnEvent(@NotNull final Entity spawnee, @Nullable final CreatureSpawner spawner) {
        super(spawnee);
        this.spawner = spawner;
    }
    
    @Nullable
    public CreatureSpawner getSpawner() {
        return this.spawner;
    }
}
