/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.spawner;

import java.util.Map;
import org.bukkit.loot.LootTable;
import org.bukkit.spawner.BaseSpawner;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface TrialSpawnerConfiguration
extends BaseSpawner {
    public float getBaseSpawnsBeforeCooldown();

    public void setBaseSpawnsBeforeCooldown(float var1);

    public float getBaseSimultaneousEntities();

    public void setBaseSimultaneousEntities(float var1);

    public float getAdditionalSpawnsBeforeCooldown();

    public void setAdditionalSpawnsBeforeCooldown(float var1);

    public float getAdditionalSimultaneousEntities();

    public void setAdditionalSimultaneousEntities(float var1);

    public Map<LootTable, Integer> getPossibleRewards();

    public void addPossibleReward(LootTable var1, int var2);

    public void removePossibleReward(LootTable var1);

    public void setPossibleRewards(Map<LootTable, Integer> var1);
}

