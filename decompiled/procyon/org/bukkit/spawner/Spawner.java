// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.spawner;

import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Spawner extends BaseSpawner
{
    void setDelay(final int p0);
    
    int getMinSpawnDelay();
    
    void setMinSpawnDelay(final int p0);
    
    int getMaxSpawnDelay();
    
    void setMaxSpawnDelay(final int p0);
    
    int getSpawnCount();
    
    void setSpawnCount(final int p0);
    
    int getMaxNearbyEntities();
    
    void setMaxNearbyEntities(final int p0);
    
    boolean isActivated();
    
    void resetTimer();
    
    void setSpawnedItem(final ItemStack p0);
}
