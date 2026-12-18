// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.spawner;

import org.bukkit.loot.LootTable;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface TrialSpawnerConfiguration extends BaseSpawner
{
    float getBaseSpawnsBeforeCooldown();
    
    void setBaseSpawnsBeforeCooldown(final float p0);
    
    float getBaseSimultaneousEntities();
    
    void setBaseSimultaneousEntities(final float p0);
    
    float getAdditionalSpawnsBeforeCooldown();
    
    void setAdditionalSpawnsBeforeCooldown(final float p0);
    
    float getAdditionalSimultaneousEntities();
    
    void setAdditionalSimultaneousEntities(final float p0);
    
    Map<LootTable, Integer> getPossibleRewards();
    
    void addPossibleReward(final LootTable p0, final int p1);
    
    void removePossibleReward(final LootTable p0);
    
    void setPossibleRewards(final Map<LootTable, Integer> p0);
}
