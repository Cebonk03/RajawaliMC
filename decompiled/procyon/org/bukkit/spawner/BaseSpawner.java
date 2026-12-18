// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.spawner;

import java.util.List;
import java.util.Collection;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.EntityType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface BaseSpawner
{
    EntityType getSpawnedType();
    
    void setSpawnedType(final EntityType p0);
    
    int getDelay();
    
    void setDelay(final int p0);
    
    int getRequiredPlayerRange();
    
    void setRequiredPlayerRange(final int p0);
    
    int getSpawnRange();
    
    void setSpawnRange(final int p0);
    
    EntitySnapshot getSpawnedEntity();
    
    void setSpawnedEntity(final EntitySnapshot p0);
    
    void setSpawnedEntity(final SpawnerEntry p0);
    
    void addPotentialSpawn(final EntitySnapshot p0, final int p1, final SpawnRule p2);
    
    void addPotentialSpawn(final SpawnerEntry p0);
    
    void setPotentialSpawns(final Collection<SpawnerEntry> p0);
    
    List<SpawnerEntry> getPotentialSpawns();
}
