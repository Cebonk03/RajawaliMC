/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.spawner;

import java.util.Collection;
import java.util.List;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.EntityType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface BaseSpawner {
    public @Nullable EntityType getSpawnedType();

    public void setSpawnedType(@Nullable EntityType var1);

    public int getDelay();

    public void setDelay(int var1);

    public int getRequiredPlayerRange();

    public void setRequiredPlayerRange(int var1);

    public int getSpawnRange();

    public void setSpawnRange(int var1);

    public @Nullable EntitySnapshot getSpawnedEntity();

    public void setSpawnedEntity(@Nullable EntitySnapshot var1);

    public void setSpawnedEntity(SpawnerEntry var1);

    public void addPotentialSpawn(EntitySnapshot var1, int var2, @Nullable SpawnRule var3);

    public void addPotentialSpawn(SpawnerEntry var1);

    public void setPotentialSpawns(Collection<SpawnerEntry> var1);

    public List<SpawnerEntry> getPotentialSpawns();
}

