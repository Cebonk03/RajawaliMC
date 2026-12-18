// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.block.TrialSpawner;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public class TrialSpawnerSpawnEvent extends EntitySpawnEvent
{
    private final TrialSpawner spawner;
    
    @ApiStatus.Internal
    public TrialSpawnerSpawnEvent(@NotNull final Entity spawnee, @NotNull final TrialSpawner spawner) {
        super(spawnee);
        this.spawner = spawner;
    }
    
    @NotNull
    public TrialSpawner getTrialSpawner() {
        return this.spawner;
    }
}
